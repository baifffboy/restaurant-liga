package ru.liga.kitchen.model;

import lombok.Data;

import java.time.OffsetDateTime;

/**
 * Заказ кухни (таблица {@code kitchen_order}).
 */
@Data
public class KitchenOrder {

    private Long id;

    private Long waiterOrderNo;

    private KitchenOrderStatus status;

    private OffsetDateTime createdAt;
}