package ru.liga.waiter.exception;

/**
 * Позиция меню с указанным идентификатором не найдена.
 */
public class MenuItemNotFoundException extends RuntimeException {

    /**
     * @param id идентификатор позиции меню
     */
    public MenuItemNotFoundException(Long id) {
        super("Позиция меню с id=" + id + " не найдена");
    }
}
