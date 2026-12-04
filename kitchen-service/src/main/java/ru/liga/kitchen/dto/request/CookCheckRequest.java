package ru.liga.kitchen.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Запрос на проверку возможности приготовления заказа.
 *
 * @param items позиции заказа
 */
@Schema(description = "Запрос проверки возможности приготовления заказа")
public record CookCheckRequest(

        @Schema(description = "Позиции заказа")
        @NotEmpty(message = "Список позиций заказа не может быть пустым")
        @Valid
        List<CookCheckItemRequest> items
) {
}
