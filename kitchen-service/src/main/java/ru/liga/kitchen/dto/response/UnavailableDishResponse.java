package ru.liga.kitchen.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Блюдо, которое кухня не может приготовить, с причиной отказа.
 *
 * @param dishName название блюда
 * @param reason   причина, по которой блюдо нельзя приготовить
 */
@Schema(description = "Блюдо, которое кухня не может приготовить")
public record UnavailableDishResponse(

        @Schema(description = "Название блюда", example = "Суши-сет")
        String dishName,

        @Schema(description = "Причина отказа", example = "Блюдо отсутствует в складских данных кухни")
        String reason
) {
}
