package ru.liga.kitchen.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Складские данные блюда: название, ингредиенты и время приготовления.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dish {

    /**
     * Идентификатор блюда.
     */
    private Long id;

    /**
     * Уникальное название блюда.
     */
    private String name;

    /**
     * Список ингредиентов.
     */
    private List<String> ingredients;

    /**
     * Время приготовления в минутах.
     */
    private Integer cookingTimeMinutes;
}
