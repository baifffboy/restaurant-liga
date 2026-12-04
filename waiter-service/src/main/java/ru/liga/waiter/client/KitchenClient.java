package ru.liga.waiter.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import ru.liga.waiter.dto.kitchen.KitchenCheckRequest;
import ru.liga.waiter.dto.kitchen.KitchenCheckResponse;

/**
 * Feign-клиент сервиса кухни.
 * Адрес задаётся свойством {@code kitchen-service.url} (по умолчанию {@code http://localhost:8082}).
 */
@FeignClient(name = "kitchen-service", url = "${kitchen-service.url:http://localhost:8082}")
public interface KitchenClient {

    /**
     * Проверяет, может ли кухня приготовить заказ.
     *
     * @param request позиции заказа
     * @return результат проверки
     */
    @PostMapping("/api/v1/kitchen/orders/check")
    KitchenCheckResponse checkOrder(@RequestBody KitchenCheckRequest request);
}
