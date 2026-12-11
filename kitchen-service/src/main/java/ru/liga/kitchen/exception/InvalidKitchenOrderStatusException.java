package ru.liga.kitchen.exception;

import ru.liga.kitchen.model.KitchenOrderStatus;

/**
 * Недопустимая смена статуса заказа кухни.
 */
public class InvalidKitchenOrderStatusException extends RuntimeException {

    /**
     * Создаёт исключение.
     *
     * @param orderNo номер заказа официанта
     * @param from    текущий статус
     * @param to      требуемый статус
     */
    public InvalidKitchenOrderStatusException(Long orderNo, KitchenOrderStatus from, KitchenOrderStatus to) {
        super("Нельзя изменить статус заказа " + orderNo + " на кухне с " + from + " на " + to);
    }
}