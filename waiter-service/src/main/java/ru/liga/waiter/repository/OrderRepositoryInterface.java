package ru.liga.waiter.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.liga.waiter.model.Order;
import ru.liga.waiter.model.OrderStatus;

import java.util.Optional;

/**
 * Контракт репозитория заказов.
 * Реализации: {@link OrderRepository} (in-memory) и {@link OrderRepositoryDb} (Spring Data JPA).
 */
public interface OrderRepositoryInterface {

    /**
     * Сохраняет заказ. Если у заказа нет идентификатора, он создаётся
     * и получает сгенерированный {@code id}; если идентификатор задан, существующая запись обновляется.
     *
     * @param order заказ для сохранения
     * @param <S>   тип заказа
     * @return сохранённый заказ с заполненным {@code id}
     */
    <S extends Order> S save(S order);

    /**
     * Ищет заказ по идентификатору. В реализации на БД позиции заказа загружаются вместе с ним.
     *
     * @param id идентификатор заказа
     * @return заказ или пустой {@link Optional}, если заказ не найден
     */
    Optional<Order> findById(Long id);

    /**
     * Возвращает страницу всех заказов. В реализации на БД позиции заказов загружаются вместе с ними.
     *
     * @param pageable параметры пагинации (номер страницы с нуля и размер страницы)
     * @return страница заказов вместе с общим количеством элементов
     */
    Page<Order> findAll(Pageable pageable);

    /**
     * Возвращает страницу заказов с указанным статусом. В реализации на БД позиции заказов загружаются вместе с ними.
     *
     * @param status   статус заказа
     * @param pageable параметры пагинации (номер страницы с нуля и размер страницы)
     * @return страница заказов с указанным статусом вместе с общим количеством таких заказов
     */
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}