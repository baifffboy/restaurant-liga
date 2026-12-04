package ru.liga.kitchen.exception;

/**
 * Блюдо с указанным идентификатором не найдено.
 */
public class DishNotFoundException extends RuntimeException {

    /**
     * @param id идентификатор блюда, которое не удалось найти
     */
    public DishNotFoundException(Long id) {
        super("Блюдо с id=" + id + " не найдено");
    }
}
