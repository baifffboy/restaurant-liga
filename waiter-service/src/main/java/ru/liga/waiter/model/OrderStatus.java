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
    CANCELLED("cancelled");

    private final String tag;
}
