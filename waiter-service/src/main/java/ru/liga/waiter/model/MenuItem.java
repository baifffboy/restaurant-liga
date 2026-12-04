package ru.liga.waiter.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

/**
 * Позиция меню.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class MenuItem {

    /**
     * Идентификатор позиции.
     */
    Long id;

    /**
     * Уникальное название блюда (совпадает с названием блюда на кухне).
     */
    String name;

    /**
     * Описание блюда.
     */
    String description;

    /**
     * Цена блюда.
     */
    BigDecimal price;
}
