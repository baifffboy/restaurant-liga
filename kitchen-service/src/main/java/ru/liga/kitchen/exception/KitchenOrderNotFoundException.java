package ru.liga.kitchen.exception;

/**
 * Заказ кухни не найден.
 */
public class KitchenOrderNotFoundException extends RuntimeException {

    /**
     * Создаёт исключение.
     *
     * @param orderNo номер заказа официанта
     */
    public KitchenOrderNotFoundException(Long orderNo) {
        super("Заказ " + orderNo + " на кухне не найден");
    }
}