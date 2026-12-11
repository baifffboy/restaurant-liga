package ru.liga.waiter.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.liga.waiter.service.OrderService;
import ru.liga.waiter.xml.kitchenerror.ErrorResponseType;
import ru.liga.waiter.xml.orderready.OrderType;

/**
 * Принимает ответы кухни: «заказ готов» и «кухня не может приготовить заказ».
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class KitchenResponseListener {

    private final OrderService orderService;
    private final XmlMessageConverter xmlMessageConverter;

    /**
     * Сообщение о готовности заказа: статус заказа меняется на «принят от кухни».
     *
     * @param xml XML по схеме order-ready.xsd
     */
    @KafkaListener(topics = KafkaTopics.ORDER_READY, groupId = "waiter-service")
    public void onOrderReady(String xml) {
        OrderType message = xmlMessageConverter.fromXml(xml, OrderType.class);
        log.info("Кухня сообщила о готовности заказа {}", message.getOrderNo());
        orderService.acceptFromKitchen(message.getOrderNo().longValue());
    }

    /**
     * Сообщение об ошибке на кухне: заказ помечается как отклонённый кухней.
     *
     * @param xml XML по схеме kitchen-error.xsd
     */
    @KafkaListener(topics = KafkaTopics.KITCHEN_ERRORS, groupId = "waiter-service")
    public void onKitchenError(String xml) {
        ErrorResponseType message = xmlMessageConverter.fromXml(xml, ErrorResponseType.class);
        log.warn("Кухня отклонила заказ {}: {}", message.getOrderNo(), message.getErrorMessage());
        orderService.rejectByKitchen(message.getOrderNo().longValue(), message.getErrorMessage());
    }
}