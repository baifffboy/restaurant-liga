package ru.liga.kitchen.kafka;


/**
 * Имена Kafka-топиков, через которые общаются сервис официантов и сервис кухни.
 */
public final class KafkaTopics {

    /**
     * Официант -> кухня: заказ на приготовление (XML по схеме kitchen-order.xsd).
     */
    public static final String KITCHEN_ORDERS = "kitchen.orders";

    /**
     * Кухня -> официант: заказ готов (XML по схеме order-ready.xsd).
     */
    public static final String ORDER_READY = "waiter.orders.ready";

    /**
     * Кухня -> официант: кухня не может приготовить заказ (XML по схеме kitchen-error.xsd).
     */
    public static final String KITCHEN_ERRORS = "waiter.orders.errors";

    private KafkaTopics() {
    }

}