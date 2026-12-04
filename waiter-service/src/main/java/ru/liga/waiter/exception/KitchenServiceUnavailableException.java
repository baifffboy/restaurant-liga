package ru.liga.waiter.exception;

/**
 * Сервис кухни недоступен или вернул ошибку.
 */
public class KitchenServiceUnavailableException extends RuntimeException {

    /**
     * @param cause исходная ошибка вызова сервиса кухни
     */
    public KitchenServiceUnavailableException(Throwable cause) {
        super("Сервис кухни временно недоступен, попробуйте повторить запрос позже", cause);
    }
}
