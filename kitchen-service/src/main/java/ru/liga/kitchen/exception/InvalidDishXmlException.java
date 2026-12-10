package ru.liga.kitchen.exception;

import lombok.Getter;

import java.util.List;

/**
 * XML-документ блюда некорректен или не соответствует XSD-схеме.
 */
@Getter
public class InvalidDishXmlException extends RuntimeException {

    /**
     * Список конкретных нарушений схемы.
     */
    private final List<String> errors;

    public InvalidDishXmlException(String message, List<String> errors) {
        super(message);
        this.errors = List.copyOf(errors);
    }
}