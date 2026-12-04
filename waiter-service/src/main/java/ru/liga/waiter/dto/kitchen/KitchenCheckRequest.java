package ru.liga.waiter.dto.kitchen;

import java.util.List;

/**
 * Запрос к сервису кухни на проверку возможности приготовления заказа.
 *
 * @param items позиции заказа
 */
public record KitchenCheckRequest(

        List<KitchenCheckItem> items
) {
}
