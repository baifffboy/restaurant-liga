package ru.liga.kitchen.model;

/**
 * Статусы заказа кухни (колонка {@code kitchen_order.status}).
 */
public enum KitchenOrderStatus {

    /**
     * Заказ принят из Kafka и создан.
     */
    CREATED,

    /**
     * Повар взял заказ в работу.
     */
    IN_WORK,

    /**
     * Заказ приготовлен, официанту отправлено сообщение.
     */
    DONE,

    /**
     * Заказ нельзя приготовить: не хватает блюд на складе.
     */
    REJECTED
}
