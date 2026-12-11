package ru.liga.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Запрос на создание пустого заказа (без позиций) — шаг 1 юзер стори.
 *
 * @param tableNumber номер стола
 * @param waiterId    идентификатор официанта из waiter_account (если не указан — 1)
 */
@Schema(description = "Запрос на создание пустого заказа")
public record DraftOrderCreateRequest(

        @Schema(description = "Номер стола", example = "5")
        @NotNull(message = "Номер стола обязателен")
        @Positive(message = "Номер стола должен быть положительным")
        Integer tableNumber,

        @Schema(description = "Идентификатор официанта", example = "1")
        @Positive(message = "Идентификатор официанта должен быть положительным")
        Long waiterId
) {
}