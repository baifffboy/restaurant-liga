package ru.liga.waiter.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.liga.waiter.model.MenuItem;

import java.util.Optional;

/**
 * Контракт репозитория позиций меню.
 * Реализации: {@link MenuItemRepository} (in-memory) и {@link MenuItemRepositoryDb} (Spring Data JPA).
 */
public interface MenuItemRepositoryInterface {

    /**
     * Сохраняет позицию меню. Если у позиции нет идентификатора, она создаётся
     * и получает сгенерированный {@code id}; если идентификатор задан, существующая запись обновляется.
     *
     * @param item позиция меню для сохранения
     * @param <S>  тип позиции меню
     * @return сохранённая позиция с заполненным {@code id}
     */
    <S extends MenuItem> S save(S item);

    /**
     * Ищет позицию меню по идентификатору.
     *
     * @param id идентификатор позиции
     * @return позиция или пустой {@link Optional}, если позиция не найдена
     */
    Optional<MenuItem> findById(Long id);

    /**
     * Ищет позицию меню по названию без учёта регистра.
     *
     * @param name название блюда
     * @return позиция или пустой {@link Optional}, если позиция не найдена
     */
    Optional<MenuItem> findByNameIgnoreCase(String name);

    /**
     * Возвращает страницу позиций меню.
     *
     * @param pageable параметры пагинации (номер страницы с нуля и размер страницы)
     * @return страница позиций меню вместе с общим количеством элементов
     */
    Page<MenuItem> findAll(Pageable pageable);

    /**
     * Проверяет, существует ли позиция меню с указанным идентификатором.
     *
     * @param id идентификатор позиции
     * @return {@code true}, если позиция существует; иначе {@code false}
     */
    boolean existsById(Long id);

    /**
     * Удаляет позицию меню по идентификатору. Если позиции с таким {@code id} нет, метод ничего не делает.
     *
     * @param id идентификатор позиции
     */
    void deleteById(Long id);
}