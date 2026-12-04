package ru.liga.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Запрос на создание заказа.
 *
 * @param tableNumber номер стола
 * @param items       позиции заказа
 * @param comment     комментарий к заказу
 */
@Schema(description = "Запрос на создание заказа")
public record OrderCreateRequest(

        @Schema(description = "Номер стола", example = "5")
        @NotNull(message = "Номер стола обязателен")
        @Positive(message = "Номер стола должен быть положительным")
        Integer tableNumber,

        @Schema(description = "Позиции заказа")
        @NotEmpty(message = "Заказ должен содержать хотя бы одну позицию")
        @Valid
        List<OrderItemRequest> items,

        @Schema(description = "Комментарий к заказу", example = "Без базилика")
        @Size(max = 255, message = "Комментарий не должен превышать 255 символов")
        String comment
) {
}
