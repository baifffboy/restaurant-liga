package ru.liga.kitchen.repository;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import ru.liga.kitchen.model.Dish;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * In-memory реализация {@link DishRepositoryInterface} в стиле MyBatis-маппера.
 * Включается профилем {@code in-memory} (spring.profiles.active=in-memory).
 * По умолчанию в проекте активен профиль {@code db} (MyBatis + PostgreSQL).
 */
@Repository
@Profile("in-memory")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DishRepository implements DishRepositoryInterface {

    Map<Long, Dish> storage = new ConcurrentHashMap<>();
    AtomicLong idSequence = new AtomicLong();

    @Override
    public Optional<Dish> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<Dish> findByName(String name) {
        return storage.values().stream()
                .filter(dish -> dish.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public boolean existsByName(String name) {
        return findByName(name).isPresent();
    }

    /**
     * Эмулирует INSERT: генерирует id (как auto-increment в БД),
     * кладёт блюдо в storage. Возвращает 1, как affected rows в MyBatis.
     * Метод синхронизирован, чтобы проверка уникальности названия и вставка не гонялись.
     */
    @Override
    public synchronized int insert(Dish dish) {
        if (existsByName(dish.getName())) {
            return 0;
        }
        dish.setId(idSequence.incrementAndGet());
        storage.put(dish.getId(), dish);
        return 1;
    }

    /**
     * Эмулирует UPDATE: заменяет существующую запись.
     * Возвращает 1, если запись была, иначе 0 — как affected rows.
     */
    @Override
    public int update(Dish dish) {
        if (dish.getId() == null || !storage.containsKey(dish.getId())) {
            return 0;
        }
        storage.put(dish.getId(), dish);
        return 1;
    }

    /**
     * Эмулирует DELETE: возвращает количество удалённых строк (0 или 1).
     */
    @Override
    public int deleteById(Long id) {
        return storage.remove(id) != null ? 1 : 0;
    }

    @Override
    public List<Dish> findByNames(Collection<String> names) {
        Set<String> lowerNames = names.stream()
                .map(name -> name.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());
        return storage.values().stream()
                .filter(dish -> lowerNames.contains(dish.getName().toLowerCase(Locale.ROOT)))
                .toList();
    }
}