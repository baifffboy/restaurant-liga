package ru.liga.waiter.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Статус заказа.
 */
@RequiredArgsConstructor
@Getter
public enum OrderStatus {

    /**
     * Заказ создан и ожидает передачи на кухню.
     */
    NEW("new"),

    /**
     * Заказ готовится на кухне.
     */
    COOKING("cooking"),

    /**
     * Заказ приготовлен и ожидает выдачи.
     */
    READY("ready"),

    /**
     * Заказ подан клиенту.
     */
    SERVED("served"),

    /**
     * Заказ отменён.
     */
    CANCELLED("cancelled"),

    /**
     * Заказ подтверждён официантом и отправлен на кухню через Kafka.
     */
    CONFIRMED("confirmed"),

    /**
     * Кухня приготовила заказ, официант принял его от кухни.
     */
    ACCEPTED_FROM_KITCHEN("accepted_from_kitchen"),

    /**
     * Кухня не может приготовить заказ (не хватает блюд).
     */
    REJECTED_BY_KITCHEN("rejected_by_kitchen");

    private final String tag;
}