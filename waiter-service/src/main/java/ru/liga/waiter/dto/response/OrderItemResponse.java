package ru.liga.waiter.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * Позиция заказа.
 *
 * @param menuItemId идентификатор позиции меню
 * @param dishName   название блюда
 * @param price      цена одной порции
 * @param quantity   количество порций
 */
@Schema(description = "Позиция заказа")
public record OrderItemResponse(

        @Schema(description = "Идентификатор позиции меню", example = "1")
        Long menuItemId,

        @Schema(description = "Название блюда", example = "Пицца Маргарита")
        String dishName,

        @Schema(description = "Цена одной порции", example = "590.00")
        BigDecimal price,

        @Schema(description = "Количество порций", example = "2")
        Integer quantity
) {
}
