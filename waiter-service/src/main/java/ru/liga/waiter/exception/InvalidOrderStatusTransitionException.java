package ru.liga.waiter.exception;

import ru.liga.waiter.model.OrderStatus;

/**
 * Недопустимый переход заказа между статусами.
 */
public class InvalidOrderStatusTransitionException extends RuntimeException {

    /**
     * @param from текущий статус
     * @param to   запрошенный статус
     */
    public InvalidOrderStatusTransitionException(OrderStatus from, OrderStatus to) {
        super("Нельзя изменить статус заказа с " + from + " на " + to);
    }
}
