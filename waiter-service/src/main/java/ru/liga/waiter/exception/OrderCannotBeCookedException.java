package ru.liga.waiter.exception;

/**
 * Кухня не может приготовить заказ.
 */
public class OrderCannotBeCookedException extends RuntimeException {

    /**
     * @param reasons описание блюд, которые кухня приготовить не может, и причин
     */
    public OrderCannotBeCookedException(String reasons) {
        super("Кухня не может приготовить заказ: " + reasons);
    }
}
