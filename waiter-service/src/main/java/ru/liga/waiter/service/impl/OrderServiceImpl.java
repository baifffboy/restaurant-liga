package ru.liga.waiter.service.impl;

import feign.FeignException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.liga.waiter.client.KitchenClient;
import ru.liga.waiter.dto.kitchen.KitchenCheckRequest;
import ru.liga.waiter.dto.kitchen.KitchenCheckResponse;
import ru.liga.waiter.dto.request.OrderCreateRequest;
import ru.liga.waiter.dto.response.OrderResponse;
import ru.liga.waiter.dto.response.OrderStatusResponse;
import ru.liga.waiter.dto.response.PageResponse;
import ru.liga.waiter.exception.*;
import ru.liga.waiter.mapper.OrderMapper;
import ru.liga.waiter.metrics.OrderMetrics;
import ru.liga.waiter.metrics.RejectionReason;
import ru.liga.waiter.model.MenuItem;
import ru.liga.waiter.model.Order;
import ru.liga.waiter.model.OrderItem;
import ru.liga.waiter.model.OrderStatus;
import ru.liga.waiter.repository.MenuItemRepositoryInterface;
import ru.liga.waiter.repository.OrderRepositoryInterface;
import ru.liga.waiter.service.OrderService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static ru.liga.waiter.model.OrderStatus.*;

/**
 * Реализация {@link OrderService}: бизнес-логика работы с заказами.
 * Так как в схеме {@code waiter_order.waiter_id} объявлен {@code NOT NULL} с FK на {@code waiter_account},
 * все создаваемые заказы приписываются фиксированному официанту {@link #DEFAULT_WAITER_ID}.
 * В проде официантов создаёт data-generator, в тестах — вставка через {@code @Sql}.
 * Хранилище (БД или память) выбирается профилем Spring: {@code db} или {@code in-memory}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderServiceImpl implements OrderService {

    /**
     * Идентификатор официанта, которому приписываются все создаваемые заказы.
     * Обязан существовать в {@code waiter_account} из-за FK-ограничения.
     */
    static final long DEFAULT_WAITER_ID = 1L;

    /**
     * Допустимые переходы между статусами заказа.
     */
    private static final Map<OrderStatus, Set<OrderStatus>> ALLOWED_TRANSITIONS = Map.of(
            NEW, EnumSet.of(COOKING, CANCELLED),
            COOKING, EnumSet.of(READY, CANCELLED),
            READY, EnumSet.of(SERVED),
            SERVED, EnumSet.noneOf(OrderStatus.class),
            CANCELLED, EnumSet.noneOf(OrderStatus.class));

    OrderRepositoryInterface orderRepository;
    MenuItemRepositoryInterface menuItemRepository;
    OrderMapper orderMapper;
    KitchenClient kitchenClient;
    OrderMetrics orderMetrics;

    @Override
    public PageResponse<OrderResponse> getOrders(int page, int size) {
        log.debug("Получение заказов: page={}, size={}", page, size);
        Page<Order> pageResult = orderRepository.findAll(PageRequest.of(page, size));
        return PageResponse.of(orderMapper.toResponseList(pageResult.getContent()),
                page, size, pageResult.getTotalElements());
    }

    @Override
    public PageResponse<OrderResponse> getOrdersByStatus(OrderStatus status, int page, int size) {
        log.debug("Получение заказов со статусом {}: page={}, size={}", status, page, size);
        Page<Order> pageResult = orderRepository.findByStatus(status, PageRequest.of(page, size));
        return PageResponse.of(orderMapper.toResponseList(pageResult.getContent()),
                page, size, pageResult.getTotalElements());
    }

    @Override
    public OrderResponse getOrder(Long id) {
        log.debug("Получение заказа id={}", id);
        return orderMapper.toResponse(findOrThrow(id));
    }

    @Override
    public OrderResponse createOrder(OrderCreateRequest request) {
        log.info("Создание заказа для стола {}, позиций: {}", request.tableNumber(), request.items().size());

        List<OrderItem> items = request.items().stream()
                .map(item -> {
                    MenuItem menuItem = menuItemRepository.findById(item.menuItemId())
                            .orElseThrow(() -> new MenuItemNotFoundException(item.menuItemId()));
                    return orderMapper.toOrderItem(menuItem, item.quantity());
                })
                .toList();

        KitchenCheckResponse check = askKitchen(items);
        if (!check.canCook()) {
            String reasons = check.unavailableDishes().stream()
                    .map(dish -> dish.dishName() + " (" + dish.reason() + ")")
                    .collect(Collectors.joining("; "));
            orderMetrics.orderRejected(RejectionReason.CANNOT_BE_COOKED);
            throw new OrderCannotBeCookedException(reasons);
        }

        BigDecimal total = items.stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Instant now = Instant.now();

        Order saved = orderRepository.save(Order.builder()
                .tableNumber(request.tableNumber())
                .waiterId(DEFAULT_WAITER_ID)
                .items(items)
                .status(NEW)
                .comment(request.comment())
                .estimatedCookingMinutes(check.estimatedCookingTimeMinutes())
                .createdAt(now)
                .updatedAt(now)
                .build());
        orderMetrics.orderCreated(total);
        log.info("Заказ создан: id={}, сумма={}", saved.getId(), saved.getTotalPrice());
        return orderMapper.toResponse(saved);
    }

    @Override
    public OrderStatusResponse getOrderStatus(Long id) {
        log.debug("Получение статуса заказа id={}", id);
        return orderMapper.toStatusResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    public OrderStatusResponse updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = findOrThrow(id);
        OrderStatus current = order.getStatus();
        log.info("Смена статуса заказа id={}: {} -> {}", id, current, newStatus);

        if (!ALLOWED_TRANSITIONS.get(current).contains(newStatus)) {
            throw new InvalidOrderStatusTransitionException(current, newStatus);
        }
        order.setStatus(newStatus);
        order.setUpdatedAt(Instant.now());
        Order saved = orderRepository.save(order);
        orderMetrics.orderStatusChanged(newStatus);
        return orderMapper.toStatusResponse(saved);
    }

    private KitchenCheckResponse askKitchen(List<OrderItem> items) {
        try {
            KitchenCheckResponse response = kitchenClient.checkOrder(
                    new KitchenCheckRequest(orderMapper.toKitchenItems(items)));
            log.info("Ответ кухни: canCook={}, время={} мин", response.canCook(),
                    response.estimatedCookingTimeMinutes());
            return response;
        } catch (FeignException e) {
            log.error("Ошибка вызова сервиса кухни, HTTP-статус: {}", e.status(), e);
            orderMetrics.orderRejected(RejectionReason.KITCHEN_UNAVAILABLE);
            throw new KitchenServiceUnavailableException(e);
        }
    }

    private Order findOrThrow(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }
}