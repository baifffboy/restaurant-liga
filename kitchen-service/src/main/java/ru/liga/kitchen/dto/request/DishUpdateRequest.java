package ru.liga.kitchen.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Запрос на изменение информации о блюде (ингредиенты и время приготовления).
 *
 * @param ingredients        новые ингредиенты
 * @param cookingTimeMinutes новое время приготовления в минутах
 */
@Schema(description = "Запрос на изменение блюда: ингредиенты и время приготовления")
public record DishUpdateRequest(

        @Schema(description = "Ингредиенты блюда", example = "[\"Спагетти\", \"Гуанчале\", \"Желтки\", \"Пекорино\"]")
        @NotEmpty(message = "Список ингредиентов не может быть пустым")
        List<@NotBlank(message = "Название ингредиента не может быть пустым") String> ingredients,

        @Schema(description = "Время приготовления, мин", example = "15")
        @NotNull(message = "Время приготовления обязательно")
        @Positive(message = "Время приготовления должно быть положительным")
        @Max(value = 1440, message = "Время приготовления не может превышать 1440 минут")
        Integer cookingTimeMinutes
) {
}
