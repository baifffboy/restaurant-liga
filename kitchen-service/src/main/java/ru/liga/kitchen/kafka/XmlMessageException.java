package ru.liga.kitchen.kafka;

/**
 * Ошибка преобразования Kafka-сообщения в XML или из XML.
 */
public class XmlMessageException extends RuntimeException {

    /**
     * Создаёт исключение.
     *
     * @param message описание ошибки
     * @param cause   исходная причина
     */
    public XmlMessageException(String message, Throwable cause) {
        super(message, cause);
    }
}