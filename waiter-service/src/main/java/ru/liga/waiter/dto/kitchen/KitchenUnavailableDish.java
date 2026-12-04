package ru.liga.waiter.dto.kitchen;

/**
 * Блюдо, которое кухня не может приготовить.
 *
 * @param dishName название блюда
 * @param reason   причина отказа
 */
public record KitchenUnavailableDish(

        String dishName,

        String reason
) {
}
