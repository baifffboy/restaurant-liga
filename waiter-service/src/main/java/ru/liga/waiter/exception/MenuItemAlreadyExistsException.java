package ru.liga.waiter.exception;

/**
 * Позиция меню с таким названием уже существует.
 */
public class MenuItemAlreadyExistsException extends RuntimeException {

    /**
     * @param name название блюда
     */
    public MenuItemAlreadyExistsException(String name) {
        super("Позиция меню с названием «" + name + "» уже существует");
    }
}
