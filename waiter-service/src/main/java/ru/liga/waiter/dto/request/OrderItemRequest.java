package ru.liga.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Позиция заказа в запросе на создание заказа.
 *
 * @param menuItemId идентификатор позиции меню
 * @param quantity   количество порций
 */
@Schema(description = "Позиция заказа")
public record OrderItemRequest(

        @Schema(description = "Идентификатор позиции меню", example = "1")
        @NotNull(message = "Идентификатор позиции меню обязателен")
        @Positive(message = "Идентификатор позиции меню должен быть положительным")
        Long menuItemId,

        @Schema(description = "Количество порций", example = "2")
        @NotNull(message = "Количество порций обязательно")
        @Positive(message = "Количество порций должно быть положительным")
        @Max(value = 50, message = "Количество порций одной позиции не может превышать 50")
        Integer quantity
) {
}
