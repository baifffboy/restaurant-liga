package ru.liga.kitchen.repository;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import ru.liga.kitchen.model.Dish;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Репозиторий-заглушка: хранит блюда в памяти приложения.
 * После подключения базы данных будет заменён на Spring Data репозиторий.
 */
@Slf4j
@Repository
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class DishRepository {

    Map<Long, Dish> storage = new ConcurrentHashMap<>();
    AtomicLong idSequence = new AtomicLong();

    /**
     * Сохраняет блюдо; при отсутствии идентификатора генерирует новый.
     *
     * @param dish блюдо
     * @return сохранённое блюдо
     */
    public Dish save(Dish dish) {
        if (dish.getId() == null) {
            dish.setId(idSequence.incrementAndGet());
        }
        storage.put(dish.getId(), dish);
        return dish;
    }

    /**
     * Ищет блюдо по идентификатору.
     *
     * @param id идентификатор блюда
     * @return блюдо или пустой {@link Optional}
     */
    public Optional<Dish> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    /**
     * Ищет блюдо по названию без учёта регистра.
     *
     * @param name название блюда
     * @return блюдо или пустой {@link Optional}
     */
    public Optional<Dish> findByName(String name) {
        return storage.values().stream()
                .filter(dish -> dish.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    /**
     * Проверяет, существует ли блюдо с таким названием (без учёта регистра).
     *
     * @param name название блюда
     * @return {@code true}, если блюдо существует
     */
    public boolean existsByName(String name) {
        return findByName(name).isPresent();
    }

    /**
     * Удаляет блюдо по идентификатору.
     *
     * @param id идентификатор блюда
     * @return {@code true}, если блюдо было удалено
     */
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
