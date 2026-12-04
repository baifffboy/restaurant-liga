package ru.liga.kitchen.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Складские данные блюда.
 *
 * @param id                 идентификатор
 * @param name               название
 * @param ingredients        ингредиенты
 * @param cookingTimeMinutes время приготовления в минутах
 */
@Schema(description = "Складские данные блюда")
public record DishResponse(

        @Schema(description = "Идентификатор блюда", example = "1")
        Long id,

        @Schema(description = "Название блюда", example = "Пицца Маргарита")
        String name,

        @Schema(description = "Ингредиенты блюда")
        List<String> ingredients,

        @Schema(description = "Время приготовления, мин", example = "15")
        Integer cookingTimeMinutes
) {
}
