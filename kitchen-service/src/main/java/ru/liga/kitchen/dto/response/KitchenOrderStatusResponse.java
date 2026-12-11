package ru.liga.kitchen.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.liga.kitchen.model.KitchenOrderStatus;

/**
 * Статус заказа кухни.
 *
 * @param orderNo номер заказа официанта
 * @param status  статус на кухне
 */
@Schema(description = "Статус заказа на кухне")
public record KitchenOrderStatusResponse(

        @Schema(description = "Номер заказа официанта", example = "1")
        Long orderNo,

        @Schema(description = "Статус на кухне", example = "IN_WORK")
        KitchenOrderStatus status
) {
}