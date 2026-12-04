package ru.liga.kitchen.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционные тесты эндпоинтов {@code /api/v1/kitchen/dishes}. Названия блюд уникальны в каждом тесте,
 * поэтому тесты не зависят друг от друга.
 */
class DishControllerIntegrationTest extends KitchenIntegrationTestBase {

    private static final String DISHES_URL = "/api/v1/kitchen/dishes";

    private static String dishJson(String name) {
        return """
                {
                  "name": "%s",
                  "ingredients": ["Свёкла", "Капуста"],
                  "cookingTimeMinutes": 20
                }
                """.formatted(name);
    }

    @Test
    @DisplayName("POST создаёт блюдо (201), GET возвращает его (200)")
    void createDishThenGetDish() throws Exception {
        String name = "Борщ-" + UUID.randomUUID();

        String body = mockMvc.perform(post(DISHES_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(dishJson(name)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        int id = JsonPath.read(body, "$.id");

        mockMvc.perform(get(DISHES_URL + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.cookingTimeMinutes").value(20));
    }

    @Test
    @DisplayName("POST блюда с уже существующим названием возвращает 409")
    void createDuplicateDishReturnsConflict() throws Exception {
        String json = dishJson("Дубликат-" + UUID.randomUUID());

        mockMvc.perform(post(DISHES_URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(post(DISHES_URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST с некорректными данными возвращает 400")
    void createInvalidDishReturnsBadRequest() throws Exception {
        String json = """
                {"name": " ", "ingredients": [], "cookingTimeMinutes": -5}
                """;

        mockMvc.perform(post(DISHES_URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(3));
    }

    @Test
    @DisplayName("GET несуществующего блюда возвращает 404")
    void getUnknownDishReturnsNotFound() throws Exception {
        mockMvc.perform(get(DISHES_URL + "/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Блюдо с id=999999 не найдено"));
    }
}