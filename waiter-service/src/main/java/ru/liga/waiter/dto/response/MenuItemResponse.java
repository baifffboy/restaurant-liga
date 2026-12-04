package ru.liga.waiter.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * Позиция меню.
 *
 * @param id          идентификатор
 * @param name        название
 * @param description описание
 * @param price       цена
 */
@Schema(description = "Позиция меню")
public record MenuItemResponse(

        @Schema(description = "Идентификатор позиции", example = "1")
        Long id,

        @Schema(description = "Название блюда", example = "Пицца Маргарита")
        String name,

        @Schema(description = "Описание блюда", example = "Классическая пицца с моцареллой и базиликом")
        String description,

        @Schema(description = "Цена блюда", example = "590.00")
        BigDecimal price
) {
}
