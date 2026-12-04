package ru.liga.kitchen.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Общее описание API сервиса кухни для Swagger UI.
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
    public OpenAPI kitchenOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Kitchen Service API")
                .description("REST API сервиса кухни: складские данные блюд и проверка возможности приготовления заказа")
                .version("1.0.0"));
    }
}
