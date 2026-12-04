package ru.liga.waiter.controller;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Интеграционные тесты эндпоинтов {@code /api/v1/menu}. Названия позиций уникальны в каждом тесте,
 * поэтому тесты не зависят друг от друга.
 */
class MenuControllerIntegrationTest extends WaiterIntegrationTestBase {

    private static final String MENU_URL = "/api/v1/menu";

    private static String menuJson(String name, String price) {
        return """
                {"name": "%s", "description": "Описание", "price": %s}
                """.formatted(name, price);
    }

    @Test
    @DisplayName("POST создаёт позицию (201), GET возвращает её в меню")
    void createMenuItemThenGetMenu() throws Exception {
        String name = "Борщ-" + UUID.randomUUID();

        mockMvc.perform(post(MENU_URL).contentType(MediaType.APPLICATION_JSON).content(menuJson(name, "320.00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.price").value(320.0));

        mockMvc.perform(get(MENU_URL).param("page", "0").param("size", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", hasItem(name)));
    }

    @Test
    @DisplayName("POST позиции с уже существующим названием возвращает 409")
    void createDuplicateMenuItemReturnsConflict() throws Exception {
        String json = menuJson("Дубликат-" + UUID.randomUUID(), "100.00");

        mockMvc.perform(post(MENU_URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated());
        mockMvc.perform(post(MENU_URL).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("POST с пустым названием и отрицательной ценой возвращает 400")
    void createInvalidMenuItemReturnsBadRequest() throws Exception {
        mockMvc.perform(post(MENU_URL).contentType(MediaType.APPLICATION_JSON).content(menuJson("", "-10")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.length()").value(2));
    }

    @Test
    @DisplayName("GET с некорректной пагинацией возвращает 400")
    void getMenuWithInvalidPaginationReturnsBadRequest() throws Exception {
        mockMvc.perform(get(MENU_URL).param("page", "-1").param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT обновляет позицию, DELETE удаляет её, повторный DELETE возвращает 404")
    void updateAndDeleteMenuItem() throws Exception {
        String name = "Тирамису-" + UUID.randomUUID();
        String body = mockMvc.perform(post(MENU_URL).contentType(MediaType.APPLICATION_JSON)
                        .content(menuJson(name, "380.00")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        int id = JsonPath.read(body, "$.id");

        mockMvc.perform(put(MENU_URL + "/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content(menuJson(name, "400.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(400.0));
        mockMvc.perform(delete(MENU_URL + "/" + id))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete(MENU_URL + "/" + id))
                .andExpect(status().isNotFound());
    }
}