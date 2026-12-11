package ru.liga.waiter.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import ru.liga.waiter.client.KitchenClient;
import ru.liga.waiter.config.TestcontainersConfig;

/**
 * Базовый класс интеграционных тестов: поднимает приложение целиком (профиль {@code db})
 * и PostgreSQL в Docker (Testcontainers).
 * Перед каждым тестом гарантирует наличие официанта с id=1 — он нужен для FK {@code waiter_order.waiter_id},
 * т.к. Testcontainers стартует с пустой БД, а data-generator в тестах не запускается.
 * Feign-клиент кухни заменён моком, остальное настоящее.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("db")
@TestPropertySource(properties = {"spring.liquibase.contexts=test", "spring.kafka.listener.auto-startup=false"})
@Sql(statements = {
        "INSERT INTO waiter_account (waiter_id, name, employment_date) "
                + "VALUES (1, 'Default Waiter', CURRENT_TIMESTAMP) "
                + "ON CONFLICT (waiter_id) DO NOTHING",
        "SELECT setval(pg_get_serial_sequence('waiter_account', 'waiter_id'), "
                + "GREATEST((SELECT MAX(waiter_id) FROM waiter_account), 1))"
})
@Import(TestcontainersConfig.class)
abstract class WaiterIntegrationTestBase {

    @MockitoBean
    KitchenClient kitchenClient;

    @Autowired
    MockMvc mockMvc;
}