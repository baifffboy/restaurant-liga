package ru.liga.waiter.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;
import ru.liga.waiter.config.TestcontainersConfig;
import ru.liga.waiter.model.Order;
import ru.liga.waiter.model.OrderStatus;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Интеграционные тесты репозитория заказов на реальном PostgreSQL (Testcontainers), профиль {@code db}.
 * Проверяют фильтрацию по статусу и пагинацию.
 * Официант с id=1 создаётся через {@link Sql} — он нужен для FK {@code waiter_order.waiter_id}.
 */
@DataJpaTest
@ActiveProfiles("db")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfig.class)
@TestPropertySource(properties = {"spring.liquibase.contexts=test", "spring.kafka.listener.auto-startup=false"})
@Sql(statements = {
        "INSERT INTO waiter_account (waiter_id, name, employment_date) "
                + "VALUES (1, 'Default Waiter', CURRENT_TIMESTAMP) "
                + "ON CONFLICT (waiter_id) DO NOTHING",
        "SELECT setval(pg_get_serial_sequence('waiter_account', 'waiter_id'), "
                + "GREATEST((SELECT MAX(waiter_id) FROM waiter_account), 1))"
})
class OrderRepositoryDbIntegrationTest {

    @Autowired
    OrderRepositoryDb orderRepositoryDb;

    @BeforeEach
    void setUp() {
        orderRepositoryDb.deleteAll();
    }

    private Order createOrder(OrderStatus status, int table) {
        return Order.builder()
                .tableNumber(table)
                .waiterId(1L)
                .status(status)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
    }

    @Test
    @DisplayName("findByStatus возвращает только заказы с указанным статусом с пагинацией")
    void findByStatusReturnsFilteredPage() {
        orderRepositoryDb.saveAll(List.of(
                createOrder(OrderStatus.NEW, 1),
                createOrder(OrderStatus.NEW, 2),
                createOrder(OrderStatus.COOKING, 3),
                createOrder(OrderStatus.READY, 4)
        ));

        Page<Order> page = orderRepositoryDb.findByStatus(OrderStatus.NEW, PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getContent()).extracting(Order::getTableNumber).containsExactlyInAnyOrder(1, 2);
        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("findAll с пагинацией возвращает корректную страницу")
    void findAllReturnsPage() {
        orderRepositoryDb.saveAll(List.of(
                createOrder(OrderStatus.NEW, 1),
                createOrder(OrderStatus.NEW, 2),
                createOrder(OrderStatus.NEW, 3)
        ));

        Page<Order> page = orderRepositoryDb.findAll(PageRequest.of(1, 2));

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.getContent()).hasSize(1);
    }
}