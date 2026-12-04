package ru.liga.waiter.repository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import ru.liga.waiter.model.MenuItem;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Репозиторий-заглушка: хранит меню в памяти приложения.
 * После подключения базы данных будет заменён на Spring Data репозиторий.
 */
@Slf4j
@Repository
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class MenuItemRepository {

    Map<Long, MenuItem> storage = new ConcurrentHashMap<>();
    AtomicLong idSequence = new AtomicLong();

    /**
     * Сохраняет позицию меню; при отсутствии идентификатора генерирует новый.
     *
     * @param item позиция меню
     * @return сохранённая позиция
     */
    public MenuItem save(MenuItem item) {
        if (item.getId() == null) {
            item.setId(idSequence.incrementAndGet());
        }
        storage.put(item.getId(), item);
        return item;
    }

    /**
     * Ищет позицию по идентификатору.
     *
     * @param id идентификатор позиции
     * @return позиция или пустой {@link Optional}
     */
    public Optional<MenuItem> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    /**
     * Ищет позицию по названию без учёта регистра.
     *
     * @param name название блюда
     * @return позиция или пустой {@link Optional}
     */
    public Optional<MenuItem> findByName(String name) {
        return storage.values().stream()
                .filter(item -> item.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * Возвращает страницу меню, отсортированного по идентификатору.
     *
     * @param page номер страницы (с нуля)
     * @param size размер страницы
     * @return позиции меню запрошенной страницы
     */
    public List<MenuItem> findAll(int page, int size) {
        List<MenuItem> sorted = storage.values().stream()
                .sorted(Comparator.comparing(MenuItem::getId))
                .toList();
        return PageSlicer.slice(sorted, page, size);
    }

    /**
     * @return общее количество позиций меню
     */
    public long count() {
        return storage.size();
    }

    /**
     * Удаляет позицию меню.
     *
     * @param id идентификатор позиции
     * @return {@code true}, если позиция была удалена
     */
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
