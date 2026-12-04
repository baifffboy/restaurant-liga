package ru.liga.waiter.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Общее описание API сервиса официантов для Swagger UI.
 * Swagger UI доступен по адресу {@code /swagger-ui/index.html}.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Метаинформация об API, отображаемая в шапке Swagger UI.
     *
     * @return описание OpenAPI
     */
    @Bean
    public OpenAPI waiterOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Waiter Service API")
                .description("REST API сервиса официантов: управление меню и заказами")
                .version("1.0.0"));
    }
}
