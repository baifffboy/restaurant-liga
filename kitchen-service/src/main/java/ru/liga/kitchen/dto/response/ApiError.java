package ru.liga.kitchen.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

/**
 * Единый формат ответа об ошибке.
 *
 * @param timestamp время возникновения ошибки
 * @param status    HTTP-статус
 * @param error     текстовое описание статуса
 * @param message   понятное пользователю сообщение
 * @param path      путь запроса
 * @param details   детали (например, список нарушенных проверок валидации)
 */
@Schema(description = "Ответ с описанием ошибки")
public record ApiError(

        @Schema(description = "Время возникновения ошибки")
        Instant timestamp,

        @Schema(description = "HTTP-статус", example = "400")
        int status,

        @Schema(description = "Описание статуса", example = "Bad Request")
        String error,

        @Schema(description = "Сообщение об ошибке", example = "Ошибка валидации запроса")
        String message,

        @Schema(description = "Путь запроса", example = "/api/v1/kitchen/dishes")
        String path,

        @Schema(description = "Детали ошибки (нарушенные проверки валидации к примеру)")
        List<String> details
) {
}
