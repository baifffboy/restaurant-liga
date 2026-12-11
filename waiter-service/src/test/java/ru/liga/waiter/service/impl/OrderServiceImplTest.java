package ru.liga.waiter.service.impl;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import ru.liga.waiter.client.KitchenClient;
import ru.liga.waiter.dto.kitchen.KitchenCheckItem;
import ru.liga.waiter.dto.kitchen.KitchenCheckRequest;
import ru.liga.waiter.dto.kitchen.KitchenCheckResponse;
import ru.liga.waiter.dto.kitchen.KitchenUnavailableDish;
import ru.liga.waiter.dto.request.OrderCreateRequest;
import ru.liga.waiter.dto.request.OrderItemRequest;
import ru.liga.waiter.dto.response.OrderResponse;
import ru.liga.waiter.dto.response.OrderStatusResponse;
import ru.liga.waiter.dto.response.PageResponse;
import ru.liga.waiter.exception.*;
import ru.liga.waiter.kafka.KitchenOrderProducer;
import ru.liga.waiter.mapper.OrderMapper;
import ru.liga.waiter.metrics.OrderMetrics;
import ru.liga.waiter.model.MenuItem;
import ru.liga.waiter.model.Order;
import ru.liga.waiter.model.OrderItem;
import ru.liga.waiter.model.OrderStatus;
import ru.liga.waiter.repository.MenuItemRepositoryInterface;
import ru.liga.waiter.repository.OrderRepositoryInterface;
import ru.liga.waiter.support.FeignExceptions;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit-тесты {@link OrderServiceImpl}. Репозитории и Feign-клиент заменены моками,
 * маппер и метрики настоящие (метрики пишутся в {@link SimpleMeterRegistry}).
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    private static final Long ORDER_ID = 10L;

    @Mock
    OrderRepositoryInterface orderRepository;

    @Mock
    MenuItemRepositoryInterface menuItemRepository;

    @Mock
    KitchenClient kitchenClient;

    @Mock
    KitchenOrderProducer kitchenOrderProducer;

    private final OrderMapper orderMapper = Mappers.getMapper(OrderMapper.class);
    private MeterRegistry meterRegistry;
    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        orderService = new OrderServiceImpl(orderRepository, menuItemRepository, orderMapper, kitchenClient,
                new OrderMetrics(meterRegistry), kitchenOrderProducer);
    }

    private OrderCreateRequest createRequest() {
        return new OrderCreateRequest(5,
                List.of(new OrderItemRequest(1L, 2), new OrderItemRequest(2L, 1)),
                "Без базилика");
    }

    private void stubMenu() {
        when(menuItemRepository.findById(1L)).thenReturn(
                Optional.of(new MenuItem(1L, "Пицца Маргарита", "Описание", new BigDecimal("590.00"))));
        when(menuItemRepository.findById(2L)).thenReturn(
                Optional.of(new MenuItem(2L, "Борщ", "Описание", new BigDecimal("320.00"))));
    }

    private Order orderWithStatus(OrderStatus status) {
        return Order.builder()
                .id(ORDER_ID)
                .tableNumber(5)
                .waiterId(1L)
                .items(List.of(new OrderItem(1L, 2L, "Борщ", new BigDecimal("320.00"), 1)))
                .status(status)
                .build();
    }

    @Test
    @DisplayName("createOrder: проверяет заказ на кухне, сохраняет со статусом NEW и пишет метрики")
    void createOrderSavesOrderAndRecordsMetrics() {
        stubMenu();
        when(kitchenClient.checkOrder(any(KitchenCheckRequest.class)))
                .thenReturn(new KitchenCheckResponse(true, 20, List.of()));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(ORDER_ID);
            return order;
        });

        OrderResponse response = orderService.createOrder(createRequest());

        assertThat(response.id()).isEqualTo(ORDER_ID);
        assertThat(response.status()).isEqualTo(OrderStatus.NEW);
        assertThat(response.tableNumber()).isEqualTo(5);
        assertThat(response.comment()).isEqualTo("Без базилика");
        assertThat(response.totalPrice()).isEqualByComparingTo("1500.00");
        assertThat(response.estimatedCookingMinutes()).isEqualTo(20);
        assertThat(response.createdAt()).isNotNull();
        assertThat(response.items()).hasSize(2);

        ArgumentCaptor<KitchenCheckRequest> captor = ArgumentCaptor.forClass(KitchenCheckRequest.class);
        verify(kitchenClient).checkOrder(captor.capture());
        assertThat(captor.getValue().items()).containsExactly(
                new KitchenCheckItem("Пицца Маргарита", 2),
                new KitchenCheckItem("Борщ", 1));

        assertThat(meterRegistry.get("waiter.orders.created").counter().count()).isEqualTo(1.0);
        assertThat(meterRegistry.get("waiter.orders.amount").summary().totalAmount()).isEqualTo(1500.0);
    }

    @Test
    @DisplayName("createOrder: бросает MenuItemNotFoundException и не обращается к кухне")
    void createOrderThrowsWhenMenuItemMissing() {
        when(menuItemRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.createOrder(createRequest()))
                .isInstanceOf(MenuItemNotFoundException.class)
                .hasMessage("Позиция меню с id=1 не найдена");
        verifyNoInteractions(kitchenClient, orderRepository);
    }

    @Test
    @DisplayName("createOrder: бросает OrderCannotBeCookedException, если кухня не может приготовить заказ")
    void createOrderThrowsWhenKitchenCannotCook() {
        stubMenu();
        when(kitchenClient.checkOrder(any(KitchenCheckRequest.class))).thenReturn(new KitchenCheckResponse(
                false, 0, List.of(new KitchenUnavailableDish("Борщ", "Нет в складских данных"))));

        assertThatThrownBy(() -> orderService.createOrder(createRequest()))
                .isInstanceOf(OrderCannotBeCookedException.class)
                .hasMessageContaining("Борщ (Нет в складских данных)");
        verify(orderRepository, never()).save(any(Order.class));
        assertThat(meterRegistry.get("waiter.orders.rejected").tag("reason", "cannot_be_cooked")
                .counter().count()).isEqualTo(1.0);
        assertThat(meterRegistry.get("waiter.orders.created").counter().count()).isZero();
    }

    @Test
    @DisplayName("createOrder: бросает KitchenServiceUnavailableException, если вызов кухни завершился ошибкой")
    void createOrderThrowsWhenKitchenUnavailable() {
        stubMenu();
        when(kitchenClient.checkOrder(any(KitchenCheckRequest.class)))
                .thenThrow(FeignExceptions.kitchenServerError());

        assertThatThrownBy(() -> orderService.createOrder(createRequest()))
                .isInstanceOf(KitchenServiceUnavailableException.class);
        verify(orderRepository, never()).save(any(Order.class));
        assertThat(meterRegistry.get("waiter.orders.rejected").tag("reason", "kitchen_unavailable")
                .counter().count()).isEqualTo(1.0);
    }

    @Test
    @DisplayName("getOrder: возвращает заказ")
    void getOrderReturnsOrder() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderWithStatus(OrderStatus.NEW)));

        OrderResponse response = orderService.getOrder(ORDER_ID);

        assertThat(response.id()).isEqualTo(ORDER_ID);
        assertThat(response.status()).isEqualTo(OrderStatus.NEW);
        assertThat(response.items()).hasSize(1);
    }

    @Test
    @DisplayName("getOrder: бросает OrderNotFoundException, если заказа нет")
    void getOrderThrowsWhenNotFound() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrder(ORDER_ID))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessage("Заказ с id=10 не найден");
    }

    @Test
    @DisplayName("getOrderStatus: возвращает идентификатор и статус заказа")
    void getOrderStatusReturnsStatus() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderWithStatus(OrderStatus.COOKING)));

        OrderStatusResponse response = orderService.getOrderStatus(ORDER_ID);

        assertThat(response.orderId()).isEqualTo(ORDER_ID);
        assertThat(response.status()).isEqualTo(OrderStatus.COOKING);
    }

    @Test
    @DisplayName("getOrders: возвращает страницу заказов")
    void getOrdersReturnsPage() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(orderRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(orderWithStatus(OrderStatus.NEW)), pageable, 1));

        PageResponse<OrderResponse> page = orderService.getOrders(0, 10);

        assertThat(page.content()).hasSize(1);
        assertThat(page.totalElements()).isEqualTo(1);
        assertThat(page.totalPages()).isEqualTo(1);
    }

    @Test
    @DisplayName("getOrdersByStatus: возвращает страницу заказов с нужным статусом")
    void getOrdersByStatusReturnsPage() {
        PageRequest pageable = PageRequest.of(0, 5);
        when(orderRepository.findByStatus(OrderStatus.READY, pageable))
                .thenReturn(new PageImpl<>(List.of(orderWithStatus(OrderStatus.READY)), pageable, 7));

        PageResponse<OrderResponse> page = orderService.getOrdersByStatus(OrderStatus.READY, 0, 5);

        assertThat(page.content()).extracting(OrderResponse::status).containsExactly(OrderStatus.READY);
        assertThat(page.totalElements()).isEqualTo(7);
        assertThat(page.totalPages()).isEqualTo(2);
    }

    @ParameterizedTest(name = "{0} -> {1} допустим")
    @CsvSource({
            "NEW, COOKING",
            "NEW, CANCELLED",
            "COOKING, READY",
            "COOKING, CANCELLED",
            "READY, SERVED"
    })
    @DisplayName("updateOrderStatus: допустимые переходы между статусами")
    void updateOrderStatusAllowsValidTransitions(OrderStatus from, OrderStatus to) {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderWithStatus(from)));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderStatusResponse response = orderService.updateOrderStatus(ORDER_ID, to);

        assertThat(response.status()).isEqualTo(to);
        assertThat(meterRegistry.get("waiter.orders.status.changes").tag("status", to.getTag())
                .counter().count()).isEqualTo(1.0);
    }

    @ParameterizedTest(name = "{0} -> {1} недопустим")
    @CsvSource({
            "NEW, READY",
            "NEW, SERVED",
            "COOKING, NEW",
            "COOKING, SERVED",
            "READY, CANCELLED",
            "SERVED, COOKING",
            "CANCELLED, NEW"
    })
    @DisplayName("updateOrderStatus: недопустимые переходы между статусами")
    void updateOrderStatusRejectsInvalidTransitions(OrderStatus from, OrderStatus to) {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.of(orderWithStatus(from)));

        assertThatThrownBy(() -> orderService.updateOrderStatus(ORDER_ID, to))
                .isInstanceOf(InvalidOrderStatusTransitionException.class)
                .hasMessage("Нельзя изменить статус заказа с " + from + " на " + to);
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("updateOrderStatus: бросает OrderNotFoundException, если заказа нет")
    void updateOrderStatusThrowsWhenOrderMissing() {
        when(orderRepository.findById(ORDER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateOrderStatus(ORDER_ID, OrderStatus.COOKING))
                .isInstanceOf(OrderNotFoundException.class);
    }
}