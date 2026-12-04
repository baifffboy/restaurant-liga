package ru.liga.waiter.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

/**
 * Позиция заказа. Название и цена фиксируются на момент создания заказа.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class OrderItem {

    /**
     * Идентификатор позиции меню.
     */
    Long menuItemId;

    /**
     * Название блюда на момент заказа.
     */
    String dishName;

    /**
     * Цена одной порции на момент заказа.
     */
    BigDecimal price;

    /**
     * Количество порций.
     */
    Integer quantity;
}
