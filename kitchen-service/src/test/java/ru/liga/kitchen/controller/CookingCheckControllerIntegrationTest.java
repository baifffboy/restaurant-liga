package ru.liga.kitchen.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционные тесты эндпоинта {@code POST /api/v1/kitchen/orders/check}.
 */
class CookingCheckControllerIntegrationTest extends KitchenIntegrationTestBase {

    private static final String CHECK_URL = "/api/v1/kitchen/orders/check";

    private static String checkJson(String dishName) {
        return """
                {"items": [{"dishName": "%s", "quantity": 2}]}
                """.formatted(dishName);
    }

    @Test
    @DisplayName("Заказ из блюда, которое есть на кухне, можно приготовить")
    void checkReturnsCanCookForExistingDish() throws Exception {
        String name = "Паста-" + UUID.randomUUID();
        String dishJson = """
                {"name": "%s", "ingredients": ["Спагетти"], "cookingTimeMinutes": 12}
                """.formatted(name);
        mockMvc.perform(post("/api/v1/kitchen/dishes").contentType(MediaType.APPLICATION_JSON).content(dishJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post(CHECK_URL).contentType(MediaType.APPLICATION_JSON).content(checkJson(name)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canCook").value(true))
                .andExpect(jsonPath("$.estimatedCookingTimeMinutes").value(12));
    }

    @Test
    @DisplayName("Заказ с блюдом, которого нет на кухне, нельзя приготовить")
    void checkReturnsUnavailableDish() throws Exception {
        String name = "Неизвестное-" + UUID.randomUUID();

        mockMvc.perform(post(CHECK_URL).contentType(MediaType.APPLICATION_JSON).content(checkJson(name)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canCook").value(false))
                .andExpect(jsonPath("$.unavailableDishes[0].dishName").value(name));
    }

    @Test
    @DisplayName("Пустой список позиций возвращает 400")
    void checkWithEmptyItemsReturnsBadRequest() throws Exception {
        mockMvc.perform(post(CHECK_URL).contentType(MediaType.APPLICATION_JSON).content("{\"items\": []}"))
                .andExpect(status().isBadRequest());
    }
}