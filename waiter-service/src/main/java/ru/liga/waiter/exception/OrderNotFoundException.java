package ru.liga.waiter.exception;

/**
 * Заказ с указанным идентификатором не найден.
 */
public class OrderNotFoundException extends RuntimeException {

    /**
     * @param id идентификатор заказа
     */
    public OrderNotFoundException(Long id) {
        super("Заказ с id=" + id + " не найден");
    }
}
