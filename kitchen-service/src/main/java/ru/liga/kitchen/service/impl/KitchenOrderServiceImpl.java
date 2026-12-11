package ru.liga.kitchen.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.liga.kitchen.dto.response.KitchenOrderStatusResponse;
import ru.liga.kitchen.exception.InvalidKitchenOrderStatusException;
import ru.liga.kitchen.exception.KitchenOrderNotFoundException;
import ru.liga.kitchen.kafka.KitchenResponseProducer;
import ru.liga.kitchen.kafka.XmlMessageConverter;
import ru.liga.kitchen.model.DishStock;
import ru.liga.kitchen.model.KitchenOrder;
import ru.liga.kitchen.model.KitchenOrderStatus;
import ru.liga.kitchen.repository.KitchenOrderRepository;
import ru.liga.kitchen.xml.kitchenorder.OrderType;
import ru.liga.kitchen.xml.kitchenorder.PositionType;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Жизненный цикл заказа на кухне: приём из Kafka, взятие в работу, завершение.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KitchenOrderServiceImpl {

    static final String NOT_ENOUGH_DISHES = "Недостаточно блюд для приготовления заказа";

    private final KitchenOrderRepository kitchenOrderRepository;
    private final KitchenResponseProducer kitchenResponseProducer;
    private final XmlMessageConverter xmlMessageConverter;

    /**
     * Принимает заказ: создаёт kitchen_order (CREATED), заполняет order_to_dish и списывает остатки.
     * Если блюд на складе не хватает — заказ сохраняется со статусом REJECTED и официанту уходит ошибка.
     *
     * @param xml сообщение по схеме kitchen-order.xsd
     */
    @Transactional
    public void acceptOrder(String xml) {
        OrderType message = xmlMessageConverter.fromXml(xml, OrderType.class);
        Long orderNo = message.getOrderNo().longValue();
        Map<String, Integer> requested = groupByName(message);
        Map<String, DishStock> stock = kitchenOrderRepository.findStockByNames(requested.keySet()).stream()
                .collect(Collectors.toMap(dish -> normalize(dish.getName()), Function.identity(), (a, b) -> a));

        List<String> shortages = findShortages(requested, stock);
        KitchenOrder order = new KitchenOrder();
        order.setWaiterOrderNo(orderNo);
        order.setCreatedAt(OffsetDateTime.now());
        order.setStatus(shortages.isEmpty() ? KitchenOrderStatus.CREATED : KitchenOrderStatus.REJECTED);
        kitchenOrderRepository.insertOrder(order);

        if (!shortages.isEmpty()) {
            kitchenResponseProducer.sendError(orderNo, NOT_ENOUGH_DISHES + ": " + String.join("; ", shortages));
            return;
        }
        requested.forEach((name, quantity) -> {
            DishStock dish = stock.get(name);
            kitchenOrderRepository.insertDish(order.getId(), dish.getId(), quantity);
            kitchenOrderRepository.decreaseBalance(dish.getId(), quantity);
        });
        log.info("Заказ {} принят кухней, kitchenOrderId={}", orderNo, order.getId());
    }

    /**
     * Повар берёт заказ в работу: CREATED -> IN_WORK.
     *
     * @param orderNo номер заказа официанта
     * @return новый статус
     */
    @Transactional
    public KitchenOrderStatusResponse startCooking(Long orderNo) {
        return changeStatus(orderNo, KitchenOrderStatus.CREATED, KitchenOrderStatus.IN_WORK);
    }

    /**
     * Повар завершает заказ: IN_WORK -> DONE и отправляет официанту сообщение о готовности.
     *
     * @param orderNo номер заказа официанта
     * @return новый статус
     */
    @Transactional
    public KitchenOrderStatusResponse completeOrder(Long orderNo) {
        KitchenOrderStatusResponse response = changeStatus(orderNo, KitchenOrderStatus.IN_WORK,
                KitchenOrderStatus.DONE);
        kitchenResponseProducer.sendReady(orderNo);
        return response;
    }

    private KitchenOrderStatusResponse changeStatus(Long orderNo, KitchenOrderStatus expected,
                                                    KitchenOrderStatus target) {
        KitchenOrder order = kitchenOrderRepository.findByWaiterOrderNo(orderNo)
                .orElseThrow(() -> new KitchenOrderNotFoundException(orderNo));
        if (order.getStatus() != expected) {
            throw new InvalidKitchenOrderStatusException(orderNo, order.getStatus(), target);
        }
        kitchenOrderRepository.updateStatus(order.getId(), target);
        log.info("Заказ {} на кухне: {} -> {}", orderNo, expected, target);
        return new KitchenOrderStatusResponse(orderNo, target);
    }

    private Map<String, Integer> groupByName(OrderType message) {
        Map<String, Integer> result = new LinkedHashMap<>();
        for (PositionType position : message.getPositions().getPosition()) {
            result.merge(normalize(position.getDishName()), position.getNum().intValue(), Integer::sum);
        }
        return result;
    }

    private List<String> findShortages(Map<String, Integer> requested, Map<String, DishStock> stock) {
        List<String> shortages = new ArrayList<>();
        requested.forEach((name, quantity) -> {
            DishStock dish = stock.get(name);
            long balance = dish == null ? 0 : dish.getBalance();
            if (balance < quantity) {
                shortages.add(name + " (нужно " + quantity + ", на складе " + balance + ")");
            }
        });
        return shortages;
    }

    private String normalize(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}