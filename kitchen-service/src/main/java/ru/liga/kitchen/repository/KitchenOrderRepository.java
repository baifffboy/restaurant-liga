package ru.liga.kitchen.repository;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import ru.liga.kitchen.model.DishStock;
import ru.liga.kitchen.model.KitchenOrder;
import ru.liga.kitchen.model.KitchenOrderStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * MyBatis-маппер для таблиц {@code kitchen_order}, {@code order_to_dish} и остатков {@code dish.balance}.
 * SQL-запросы находятся в {@code resources/mapper/KitchenOrderRepository.xml}.
 */
@Mapper
public interface KitchenOrderRepository {

    /**
     * Сохраняет заказ кухни, сгенерированный id записывается в {@code order}.
     *
     * @param order заказ кухни
     */
    void insertOrder(KitchenOrder order);

    /**
     * Сохраняет позицию заказа кухни (линковочная таблица order_to_dish).
     *
     * @param kitchenOrderId идентификатор заказа кухни
     * @param dishId         идентификатор блюда
     * @param quantity       количество порций
     */
    void insertDish(@Param("kitchenOrderId") Long kitchenOrderId,
                    @Param("dishId") Long dishId,
                    @Param("quantity") Integer quantity);

    /**
     * Ищет последний заказ кухни по номеру заказа официанта.
     *
     * @param waiterOrderNo номер заказа в сервисе официантов
     * @return заказ кухни
     */
    Optional<KitchenOrder> findByWaiterOrderNo(@Param("waiterOrderNo") Long waiterOrderNo);

    /**
     * Меняет статус заказа кухни.
     *
     * @param id     идентификатор заказа кухни
     * @param status новый статус
     * @return количество обновлённых строк
     */
    int updateStatus(@Param("id") Long id, @Param("status") KitchenOrderStatus status);

    /**
     * Возвращает остатки блюд по названиям (без учёта регистра).
     *
     * @param names названия блюд
     * @return найденные блюда с остатками
     */
    List<DishStock> findStockByNames(@Param("names") Collection<String> names);

    /**
     * Списывает блюда со склада, если их хватает.
     *
     * @param dishId   идентификатор блюда
     * @param quantity количество
     * @return 1 — списано, 0 — не хватило остатка
     */
    int decreaseBalance(@Param("dishId") Long dishId, @Param("quantity") Integer quantity);
}