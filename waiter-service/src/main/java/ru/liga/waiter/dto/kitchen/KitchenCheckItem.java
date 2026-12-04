package ru.liga.waiter.dto.kitchen;

/**
 * Позиция заказа в запросе к сервису кухни.
 *
 * @param dishName название блюда
 * @param quantity количество порций
 */
public record KitchenCheckItem(

        String dishName,

        Integer quantity
) {
}
