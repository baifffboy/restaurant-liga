package ru.liga.kitchen.exception;

/**
 * Блюдо с таким названием уже существует.
 */
public class DishAlreadyExistsException extends RuntimeException {

    /**
     * @param name название блюда, которое уже есть на складе
     */
    public DishAlreadyExistsException(String name) {
        super("Блюдо с названием «" + name + "» уже существует");
    }
}
