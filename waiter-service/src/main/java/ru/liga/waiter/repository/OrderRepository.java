package ru.liga.waiter.repository;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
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
 * In-memory реализация {@link OrderRepositoryInterface}. Активна в профиле {@code in-memory}.
 */
@Repository
@Profile("in-memory")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OrderRepository implements OrderRepositoryInterface {

    Map<Long, Order> storage = new ConcurrentHashMap<>();
    AtomicLong idSequence = new AtomicLong();

    @Override
    public <S extends Order> S save(S order) {
        if (order.getId() == null) {
            order.setId(idSequence.incrementAndGet());
        }
        storage.put(order.getId(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Page<Order> findAll(Pageable pageable) {
        List<Order> sorted = storage.values().stream()
                .sorted(Comparator.comparing(Order::getId))
                .toList();
        return toPage(sorted, pageable);
    }

    @Override
    public Page<Order> findByStatus(OrderStatus status, Pageable pageable) {
        List<Order> sorted = storage.values().stream()
                .filter(order -> order.getStatus() == status)
                .sorted(Comparator.comparing(Order::getId))
                .toList();
        return toPage(sorted, pageable);
    }

    private Page<Order> toPage(List<Order> sorted, Pageable pageable) {
        int from = (int) Math.min(pageable.getOffset(), sorted.size());
        int to = Math.min(from + pageable.getPageSize(), sorted.size());
        return new PageImpl<>(sorted.subList(from, to), pageable, sorted.size());
    }
}