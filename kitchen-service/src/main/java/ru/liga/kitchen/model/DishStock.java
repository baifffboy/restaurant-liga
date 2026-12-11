package ru.liga.kitchen.model;

import lombok.Data;

/**
 * Остаток блюда на складе кухни (колонки {@code dish_id, short_name, balance}).
 */
@Data
public class DishStock {

    private Long id;

    private String name;

    private Long balance;
}