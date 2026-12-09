package ru.liga.kitchen.repository;

import org.apache.ibatis.annotations.Param;
import ru.liga.kitchen.model.Dish;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Контракт репозитория блюд в стиле MyBatis-маппера.
 * Реализации: {@link DishRepository} (in-memory) и {@link DishRepositoryDb} (MyBatis).
 */
public interface DishRepositoryInterface {

    /**
     * Ищет блюдо по идентификатору.
     *
     * @param id идентификатор блюда
     * @return блюдо или пустой {@link Optional}, если блюдо не найдено
     */
    Optional<Dish> findById(@Param("id") Long id);

    /**
     * Ищет блюдо по названию без учёта регистра.
     *
     * @param name название блюда
     * @return блюдо или пустой {@link Optional}, если блюдо не найдено
     */
    Optional<Dish> findByName(@Param("name") String name);

    /**
     * Проверяет, существует ли блюдо с таким названием (без учёта регистра).
     *
     * @param name название блюда
     * @return {@code true}, если блюдо существует; иначе {@code false}
     */
    boolean existsByName(@Param("name") String name);

    /**
     * Вставляет новое блюдо. Идентификатор генерируется (в БД — auto-increment,
     * в in-memory реализации — счётчиком) и записывается в переданный объект.
     *
     * @param dish блюдо для вставки; после вызова должен содержать сгенерированный {@code id}
     * @return количество вставленных строк (обычно {@code 1})
     */
    int insert(Dish dish);

    /**
     * Обновляет ингредиенты и время приготовления существующего блюда.
     * Блюдо идентифицируется по {@link Dish#getId()}; название не изменяется.
     *
     * @param dish блюдо с новыми ингредиентами и временем приготовления
     * @return количество обновлённых строк ({@code 0}, если блюдо с таким {@code id} не найдено)
     */
    int update(Dish dish);

    /**
     * Удаляет блюдо по идентификатору.
     *
     * @param id идентификатор блюда
     * @return количество удалённых строк ({@code 0}, если блюдо с таким {@code id} не найдено)
     */
    int deleteById(@Param("id") Long id);

    /**
     * Ищет блюда по списку названий без учёта регистра одним запросом.
     * Названия, для которых блюда нет, в результат не попадают.
     *
     * @param names названия блюд; не должен быть пустым
     * @return найденные блюда (пустой список, если ничего не найдено)
     */
    List<Dish> findByNames(@Param("names") Collection<String> names);
}