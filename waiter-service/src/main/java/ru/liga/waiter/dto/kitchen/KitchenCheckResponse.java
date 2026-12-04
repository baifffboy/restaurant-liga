package ru.liga.waiter.dto.kitchen;

import java.util.List;

/**
 * Ответ сервиса кухни на проверку возможности приготовления заказа.
 *
 * @param canCook                     можно ли приготовить весь заказ
 * @param estimatedCookingTimeMinutes ориентировочное время приготовления, мин
 * @param unavailableDishes           блюда, которые приготовить нельзя
 */
public record KitchenCheckResponse(

        boolean canCook,

        int estimatedCookingTimeMinutes,

        List<KitchenUnavailableDish> unavailableDishes
) {
}
