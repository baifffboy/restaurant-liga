package ru.liga.waiter.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import ru.liga.waiter.model.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Заказ клиента.
 *
 * @param id                      идентификатор
 * @param tableNumber             номер стола
 * @param items                   позиции заказа
 * @param totalPrice              итоговая стоимость
 * @param status                  статус
 * @param comment                 комментарий
 * @param estimatedCookingMinutes ориентировочное время приготовления, мин
 * @param createdAt               время создания
 * @param updatedAt               время последнего изменения
 */
@Schema(description = "Заказ клиента")
public record OrderResponse(

        @Schema(description = "Идентификатор заказа", example = "1")
        Long id,

        @Schema(description = "Номер стола", example = "5")
        Integer tableNumber,

        @Schema(description = "Позиции заказа")
        List<OrderItemResponse> items,

        @Schema(description = "Итоговая стоимость заказа", example = "1180.00")
        BigDecimal totalPrice,

        @Schema(description = "Статус заказа", example = "NEW")
        OrderStatus status,

        @Schema(description = "Комментарий к заказу", example = "Без базилика")
        String comment,

        @Schema(description = "Ориентировочное время приготовления, мин", example = "15")
        Integer estimatedCookingMinutes,

        @Schema(description = "Время создания заказа")
        Instant createdAt,

        @Schema(description = "Время последнего изменения заказа")
        Instant updatedAt
) {
}
