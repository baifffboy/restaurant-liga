package ru.liga.waiter.model;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Заказ клиента.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Order {

    /**
     * Идентификатор заказа.
     */
    Long id;

    /**
     * Номер стола.
     */
    Integer tableNumber;

    /**
     * Позиции заказа.
     */
    List<OrderItem> items;

    /**
     * Итоговая стоимость заказа.
     */
    BigDecimal totalPrice;

    /**
     * Текущий статус заказа.
     */
    OrderStatus status;

    /**
     * Комментарий к заказу.
     */
    String comment;

    /**
     * Ориентировочное время приготовления, мин (по оценке кухни).
     */
    Integer estimatedCookingMinutes;

    /**
     * Время создания заказа.
     */
    Instant createdAt;

    /**
     * Время последнего изменения заказа.
     */
    Instant updatedAt;
}
