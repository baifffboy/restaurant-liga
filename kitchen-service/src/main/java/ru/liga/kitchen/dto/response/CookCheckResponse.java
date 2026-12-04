package ru.liga.kitchen.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Результат проверки возможности приготовления заказа.
 *
 * @param canCook                     можно ли приготовить весь заказ
 * @param estimatedCookingTimeMinutes ориентировочное время приготовления (0, если заказ приготовить нельзя)
 * @param unavailableDishes           блюда, которые приготовить нельзя
 */
@Schema(description = "Результат проверки возможности приготовления заказа")
public record CookCheckResponse(

        @Schema(description = "Можно ли приготовить весь заказ", example = "true")
        boolean canCook,

        @Schema(description = "Ориентировочное время приготовления, мин (0, если заказ приготовить нельзя)", example = "15")
        int estimatedCookingTimeMinutes,

        @Schema(description = "Блюда, которые приготовить нельзя")
        List<UnavailableDishResponse> unavailableDishes
) {
}
