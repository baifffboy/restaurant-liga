package ru.liga.kitchen.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * Запрос на добавление информации о новом блюде.
 *
 * @param name               название блюда
 * @param ingredients        ингредиенты
 * @param cookingTimeMinutes время приготовления в минутах
 */
@Schema(description = "Запрос на добавление блюда на склад кухни")
public record DishCreateRequest(

        @Schema(description = "Название блюда", example = "Паста Карбонара")
        @NotBlank(message = "Название блюда не может быть пустым")
        @Size(max = 100, message = "Название блюда не должно превышать 100 символов")
        String name,

        @Schema(description = "Ингредиенты блюда", example = "[\"Спагетти\", \"Бекон\", \"Яйцо\", \"Пармезан\"]")
        @NotEmpty(message = "Список ингредиентов не может быть пустым")
        List<@NotBlank(message = "Название ингредиента не может быть пустым") String> ingredients,

        @Schema(description = "Время приготовления, мин", example = "12")
        @NotNull(message = "Время приготовления обязательно")
        @Positive(message = "Время приготовления должно быть положительным")
        @Max(value = 1440, message = "Время приготовления не может превышать 1440 минут")
        Integer cookingTimeMinutes
) {
}
