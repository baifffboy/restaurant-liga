package ru.liga.waiter.exception;

import ru.liga.waiter.model.OrderStatus;

/**
 * Позиции можно добавлять только в заказ со статусом NEW.
 */
public class OrderNotEditableException extends RuntimeException {

    /**
     * Создаёт исключение.
     *
     * @param id     номер заказа
     * @param status текущий статус заказа
     */
    public OrderNotEditableException(Long id, OrderStatus status) {
        super("В заказ " + id + " нельзя добавлять позиции: статус " + status);
    }
}