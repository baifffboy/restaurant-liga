package ru.liga.waiter.repository;

import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.liga.waiter.model.Order;
import ru.liga.waiter.model.OrderStatus;

import java.util.Optional;

/**
 * Spring Data репозиторий заказов. Активен в профиле {@code db}.
 * Позиции заказа подгружаются жадно через {@link EntityGraph},
 * чтобы избежать {@code LazyInitializationException} при маппинге в DTO.
 */
@Profile("db")
public interface OrderRepositoryDb extends JpaRepository<Order, Long>, OrderRepositoryInterface {

    @Override
    @EntityGraph(attributePaths = "items")
    Optional<Order> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "items")
    Page<Order> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = "items")
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
}