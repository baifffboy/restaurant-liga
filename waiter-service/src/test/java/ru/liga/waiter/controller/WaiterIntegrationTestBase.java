package ru.liga.waiter.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import ru.liga.waiter.client.KitchenClient;

/**
 * Базовый класс интеграционных тестов: поднимает приложение целиком и PostgreSQL в Docker (Testcontainers).
 * Для запуска нужен работающий Docker. Feign-клиент кухни заменён моком, остальное настоящее.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
abstract class WaiterIntegrationTestBase {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @MockitoBean
    KitchenClient kitchenClient;

    @Autowired
    MockMvc mockMvc;
}