package ru.liga.waiter.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.liga.waiter.model.OrderStatus;

/**
 * Статус заказа.
 *
 * @param orderId идентификатор заказа
 * @param status  текущий статус
 */
@Schema(description = "Статус заказа")
public record OrderStatusResponse(

        @Schema(description = "Идентификатор заказа", example = "1")
        Long orderId,

        @Schema(description = "Текущий статус заказа", example = "COOKING")
        OrderStatus status
) {
}
