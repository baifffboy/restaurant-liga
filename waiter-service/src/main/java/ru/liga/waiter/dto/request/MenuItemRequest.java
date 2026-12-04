package ru.liga.waiter.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Запрос на создание или изменение позиции меню.
 *
 * @param name        название блюда
 * @param description описание блюда
 * @param price       цена блюда
 */
@Schema(description = "Запрос на создание или изменение позиции меню")
public record MenuItemRequest(

        @Schema(description = "Название блюда (должно совпадать с названием блюда на кухне)", example = "Паста Карбонара")
        @NotBlank(message = "Название блюда не может быть пустым")
        @Size(max = 100, message = "Название блюда не должно превышать 100 символов")
        String name,

        @Schema(description = "Описание блюда", example = "Спагетти с беконом и сливочным соусом")
        @Size(max = 500, message = "Описание не должно превышать 500 символов")
        String description,

        @Schema(description = "Цена блюда", example = "520.00")
        @NotNull(message = "Цена обязательна")
        @PositiveOrZero(message = "Цена не может быть отрицательной")
        @Digits(integer = 8, fraction = 2, message = "Цена должна содержать не более 8 цифр до запятой и 2 после")
        BigDecimal price
) {
}
