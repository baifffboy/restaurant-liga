package ru.liga.waiter.repository;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Repository;
import ru.liga.waiter.model.Order;
import ru.liga.waiter.model.OrderStatus;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Репозиторий-заглушка: хранит заказы в памяти приложения.
 * После подключения базы данных будет заменён на Spring Data репозиторий.
 */
@Repository
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderRepository {

    Map<Long, Order> storage = new ConcurrentHashMap<>();
    AtomicLong idSequence = new AtomicLong();

    /**
     * Сохраняет заказ; при отсутствии идентификатора генерирует новый.
     *
     * @param order заказ
     * @return сохранённый заказ
     */
    public Order save(Order order) {
        if (order.getId() == null) {
            order.setId(idSequence.incrementAndGet());
        }
        storage.put(order.getId(), order);
        return order;
    }

    /**
     * Ищет заказ по идентификатору.
     *
     * @param id идентификатор заказа
     * @return заказ или пустой {@link Optional}
     */
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    /**
     * Возвращает страницу всех заказов, отсортированных по идентификатору.
     *
     * @param page номер страницы (с нуля)
     * @param size размер страницы
     * @return заказы запрошенной страницы
     */
    public List<Order> findAll(int page, int size) {
        List<Order> sorted = storage.values().stream()
                .sorted(Comparator.comparing(Order::getId))
                .toList();
        return PageSlicer.slice(sorted, page, size);
    }

    /**
     * @return общее количество заказов
     */
    public long count() {
        return storage.size();
    }

    /**
     * Возвращает страницу заказов с указанным статусом.
     *
     * @param status статус заказа
     * @param page   номер страницы (с нуля)
     * @param size   размер страницы
     * @return заказы запрошенной страницы
     */
    public List<Order> findByStatus(OrderStatus status, int page, int size) {
        List<Order> sorted = storage.values().stream()
                .filter(order -> order.getStatus() == status)
                .sorted(Comparator.comparing(Order::getId))
                .toList();
        return PageSlicer.slice(sorted, page, size);
    }

    /**
     * @param status статус заказа
     * @return количество заказов с указанным статусом
     */
    public long countByStatus(OrderStatus status) {
        return storage.values().stream().filter(order -> order.getStatus() == status).count();
    }
}
