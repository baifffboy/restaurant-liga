package ru.liga.waiter.support;

import feign.FeignException;
import feign.Request;
import feign.Response;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Фабрика Feign-исключений для тестов: имитирует ошибку при вызове сервиса кухни.
 */
public final class FeignExceptions {

    private FeignExceptions() {
    }

    /**
     * Создаёт исключение, которое Feign бросает при ответе кухни со статусом 500.
     *
     * @return Feign-исключение
     */
    public static FeignException kitchenServerError() {
        Request request = Request.create(Request.HttpMethod.POST,
                "http://kitchen-service/api/v1/kitchen/orders/check",
                Map.of(), null, StandardCharsets.UTF_8, null);
        Response response = Response.builder()
                .status(500)
                .reason("Internal Server Error")
                .request(request)
                .headers(Map.of())
                .build();
        return FeignException.errorStatus("KitchenClient#checkOrder", response);
    }
}