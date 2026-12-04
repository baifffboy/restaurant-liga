package ru.liga.kitchen.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Позиция заказа в запросе проверки возможности приготовления.
 *
 * @param dishName название блюда
 * @param quantity количество порций
 */
@Schema(description = "Позиция заказа для проверки кухней")
public record CookCheckItemRequest(

        @Schema(description = "Название блюда", example = "Пицца Маргарита")
        @NotBlank(message = "Название блюда не может быть пустым")
        String dishName,

        @Schema(description = "Количество порций", example = "2")
        @NotNull(message = "Количество порций обязательно")
        @Positive(message = "Количество порций должно быть положительным")
        @Max(value = 100, message = "Количество порций не может превышать 100")
        Integer quantity
) {
}
