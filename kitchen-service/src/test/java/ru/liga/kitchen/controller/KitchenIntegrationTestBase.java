package ru.liga.kitchen.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import ru.liga.kitchen.config.TestcontainersConfig;

/**
 * Базовый класс интеграционных тестов: поднимает приложение целиком (профиль {@code db})
 * и PostgreSQL в Docker (Testcontainers).
 * Контейнер объявлен бином в {@link TestcontainersConfig}, поэтому его жизненный цикл привязан
 * к Spring-контексту (контекст кэшируется между тестовыми классами — контейнер и JDBC URL не меняются).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("db")
@TestPropertySource(properties = {"spring.liquibase.contexts=test", "spring.kafka.listener.auto-startup=false"})
@Import(TestcontainersConfig.class)
abstract class KitchenIntegrationTestBase {

    @Autowired
    MockMvc mockMvc;
}