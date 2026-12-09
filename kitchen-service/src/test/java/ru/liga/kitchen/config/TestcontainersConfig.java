package ru.liga.kitchen.config;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Конфигурация Testcontainers для интеграционных тестов kitchen-service.
 * Контейнер объявлен как Spring-бин, поэтому его жизненный цикл привязан к жизненному циклу
 * Spring-контекста: пока контекст жив (а он кэшируется между тестовыми классами),
 * контейнер тоже жив, и JDBC URL не меняется.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfig {

    /**
     * PostgreSQL-контейнер для интеграционных тестов.
     * Аннотация {@link ServiceConnection} автоматически подставляет URL, логин и пароль
     * контейнера в {@code spring.datasource.*}.
     *
     * @return запущенный контейнер PostgreSQL 17
     */
    @Bean
    @ServiceConnection
    public PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer("postgres:17");
    }
}