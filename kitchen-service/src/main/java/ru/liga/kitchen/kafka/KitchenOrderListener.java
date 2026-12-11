package ru.liga.kitchen.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.liga.kitchen.service.impl.KitchenOrderServiceImpl;

/**
 * Слушатель заказов, которые официант отправляет на кухню.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KitchenOrderListener {

    private final KitchenOrderServiceImpl kitchenOrderService;

    /**
     * Принимает заказ (XML по схеме kitchen-order.xsd).
     *
     * @param xml тело сообщения
     */
    @KafkaListener(topics = KafkaTopics.KITCHEN_ORDERS, groupId = "kitchen-service")
    public void onOrder(String xml) {
        log.info("Получен заказ из Kafka");
        log.debug("Сообщение: {}", xml);
        kitchenOrderService.acceptOrder(xml);
    }
}