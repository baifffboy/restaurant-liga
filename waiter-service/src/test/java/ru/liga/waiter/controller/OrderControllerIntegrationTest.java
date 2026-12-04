package ru.liga.waiter.controller;

import com.jayway.jsonpath.JsonPath;
import io.micrometer.core.instrument.MeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import ru.liga.waiter.dto.kitchen.KitchenCheckRequest;
import ru.liga.waiter.dto.kitchen.KitchenCheckResponse;
import ru.liga.waiter.dto.kitchen.KitchenUnavailableDish;
import ru.liga.waiter.support.FeignExceptions;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционные тесты эндпоинтов {@code /api/v1/orders}. Позиция меню создаётся через API в каждом тесте.
 */
class OrderControllerIntegrationTest extends WaiterIntegrationTestBase {

    private static final String ORDERS_URL = "/api/v1/orders";

    @Autowired
    MeterRegistry meterRegistry;

    private int createMenuItem() throws Exception {
        String json = """
                {"name": "Пицца-%s", "description": "Описание", "price": 590.00}
                """.formatted(UUID.randomUUID());
        String body = mockMvc.perform(post("/api/v1/menu").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return JsonPath.read(body, "$.id");
    }

    private static String orderJson(int menuItemId) {
        return """
                {"tableNumber": 5, "items": [{"menuItemId": %d, "quantity": 2}], "comment": "Без базилика"}
                """.formatted(menuItemId);
    }

    private void kitchenCanCook() {
        when(kitchenClient.checkOrder(any(KitchenCheckRequest.class)))
                .thenReturn(new KitchenCheckResponse(true, 20, List.of()));
    }

    @Test
    @DisplayName("POST создаёт заказ (201): считает сумму, ставит статус NEW, увеличивает бизнес-метрику")
    void createOrderReturnsCreated() throws Exception {
        kitchenCanCook();
        int menuItemId = createMenuItem();

        mockMvc.perform(post(ORDERS_URL).contentType(MediaType.APPLICATION_JSON).content(orderJson(menuItemId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.totalPrice").value(1180.0))
                .andExpect(jsonPath("$.estimatedCookingMinutes").value(20));

        assertThat(meterRegistry.get("waiter.orders.created").counter().count()).isGreaterThanOrEqualTo(1.0);
    }

    @Test
    @DisplayName("POST возвращает 409, если кухня не может приготовить заказ")
    void createOrderReturnsConflictWhenKitchenCannotCook() throws Exception {
        when(kitchenClient.checkOrder(any(KitchenCheckRequest.class))).thenReturn(new KitchenCheckResponse(
                false, 0, List.of(new KitchenUnavailableDish("Пицца", "Нет в складских данных"))));
        int menuItemId = createMenuItem();

        mockMvc.perform(post(ORDERS_URL).contentType(MediaType.APPLICATION_JSON).content(orderJson(menuItemId)))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST возвращает 503, если сервис кухни недоступен")
    void createOrderReturnsServiceUnavailableWhenKitchenFails() throws Exception {
        when(kitchenClient.checkOrder(any(KitchenCheckRequest.class)))
                .thenThrow(FeignExceptions.kitchenServerError());
        int menuItemId = createMenuItem();

        mockMvc.perform(post(ORDERS_URL).contentType(MediaType.APPLICATION_JSON).content(orderJson(menuItemId)))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    @DisplayName("POST с несуществующей позицией меню возвращает 404, с некорректными данными 400")
    void createOrderWithInvalidDataReturnsError() throws Exception {
        mockMvc.perform(post(ORDERS_URL).contentType(MediaType.APPLICATION_JSON).content(orderJson(999999)))
                .andExpect(status().isNotFound());

        mockMvc.perform(post(ORDERS_URL).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tableNumber\": 0, \"items\": []}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Жизненный цикл заказа: статус NEW, смена на COOKING, недопустимая смена на SERVED")
    void orderStatusLifecycle() throws Exception {
        kitchenCanCook();
        int menuItemId = createMenuItem();
        String body = mockMvc.perform(post(ORDERS_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(orderJson(menuItemId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        int orderId = JsonPath.read(body, "$.id");

        mockMvc.perform(get(ORDERS_URL + "/" + orderId + "/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("NEW"));
        mockMvc.perform(patch(ORDERS_URL + "/" + orderId + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"COOKING\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COOKING"));
        mockMvc.perform(patch(ORDERS_URL + "/" + orderId + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"SERVED\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(get(ORDERS_URL + "/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COOKING"));
    }

    @Test
    @DisplayName("GET несуществующего заказа возвращает 404, неизвестный статус в фильтре 400")
    void getOrderErrors() throws Exception {
        mockMvc.perform(get(ORDERS_URL + "/999999"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get(ORDERS_URL + "/status/UNKNOWN"))
                .andExpect(status().isBadRequest());
    }
}