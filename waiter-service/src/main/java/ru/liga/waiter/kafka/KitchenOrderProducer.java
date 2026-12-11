package ru.liga.waiter.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.liga.waiter.model.Order;
import ru.liga.waiter.model.OrderItem;
import ru.liga.waiter.xml.kitchenorder.OrderType;
import ru.liga.waiter.xml.kitchenorder.PositionType;
import ru.liga.waiter.xml.kitchenorder.PositionsType;

import java.math.BigInteger;

/**
 * Отправляет подтверждённый заказ на кухню через Kafka в формате XML (схема kitchen-order.xsd).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KitchenOrderProducer {

    private static final String ROOT_ELEMENT = "order";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final XmlMessageConverter xmlMessageConverter;

    /**
     * Отправляет заказ на кухню. Ключ сообщения — номер заказа.
     *
     * @param order подтверждённый заказ с позициями
     */
    public void send(Order order) {
        OrderType message = new OrderType();
        message.setOrderNo(BigInteger.valueOf(order.getId()));
        PositionsType positions = new PositionsType();
        for (OrderItem item : order.getItems()) {
            PositionType position = new PositionType();
            position.setDishName(item.getDishName());
            position.setNum(BigInteger.valueOf(item.getQuantity()));
            positions.getPosition().add(position);
        }
        message.setPositions(positions);

        String xml = xmlMessageConverter.toXml(ROOT_ELEMENT, OrderType.class, message);
        log.info("Отправка заказа {} на кухню, топик {}", order.getId(), KafkaTopics.KITCHEN_ORDERS);
        log.debug("Сообщение: {}", xml);
        kafkaTemplate.send(KafkaTopics.KITCHEN_ORDERS, String.valueOf(order.getId()), xml);
    }
}