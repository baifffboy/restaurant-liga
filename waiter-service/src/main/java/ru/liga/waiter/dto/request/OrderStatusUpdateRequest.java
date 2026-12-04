package ru.liga.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import ru.liga.waiter.model.OrderStatus;

/**
 * Запрос на обновление статуса заказа.
 *
 * @param status новый статус
 */
@Schema(description = "Запрос на обновление статуса заказа")
public record OrderStatusUpdateRequest(

        @Schema(description = "Новый статус заказа", example = "COOKING")
        @NotNull(message = "Статус заказа обязателен")
        OrderStatus status
) {
}
