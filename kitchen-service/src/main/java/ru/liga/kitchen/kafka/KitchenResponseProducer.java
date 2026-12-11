package ru.liga.kitchen.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import ru.liga.kitchen.xml.kitchenerror.ErrorResponseType;
import ru.liga.kitchen.xml.orderready.OrderType;

import java.math.BigInteger;

/**
 * Отправляет ответы кухни в сервис официантов через Kafka (XML).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KitchenResponseProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final XmlMessageConverter xmlMessageConverter;

    /**
     * Сообщение о готовности заказа (схема order-ready.xsd).
     *
     * @param orderNo номер заказа официанта
     */
    public void sendReady(Long orderNo) {
        OrderType message = new OrderType();
        message.setOrderNo(BigInteger.valueOf(orderNo));
        String xml = xmlMessageConverter.toXml("order", OrderType.class, message);
        log.info("Заказ {} готов, отправка в топик {}", orderNo, KafkaTopics.ORDER_READY);
        kafkaTemplate.send(KafkaTopics.ORDER_READY, String.valueOf(orderNo), xml);
    }

    /**
     * Сообщение об ошибке на кухне (схема kitchen-error.xsd).
     *
     * @param orderNo      номер заказа официанта
     * @param errorMessage текст ошибки
     */
    public void sendError(Long orderNo, String errorMessage) {
        ErrorResponseType message = new ErrorResponseType();
        message.setOrderNo(BigInteger.valueOf(orderNo));
        message.setErrorMessage(errorMessage);
        String xml = xmlMessageConverter.toXml("errorResponse", ErrorResponseType.class, message);
        log.warn("Заказ {} не может быть приготовлен, отправка в топик {}", orderNo, KafkaTopics.KITCHEN_ERRORS);
        kafkaTemplate.send(KafkaTopics.KITCHEN_ERRORS, String.valueOf(orderNo), xml);
    }
}