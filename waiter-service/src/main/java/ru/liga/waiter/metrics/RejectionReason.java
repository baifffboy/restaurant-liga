package ru.liga.waiter.metrics;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Причина, по которой заказ не удалось создать.
 */
@Getter
@RequiredArgsConstructor
public enum RejectionReason {

    /**
     * Кухня не может приготовить заказ.
     */
    CANNOT_BE_COOKED("cannot_be_cooked"),

    /**
     * Сервис кухни недоступен.
     */
    KITCHEN_UNAVAILABLE("kitchen_unavailable");

    private final String tag;
}