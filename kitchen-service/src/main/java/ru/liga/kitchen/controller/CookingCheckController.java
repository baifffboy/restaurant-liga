package ru.liga.kitchen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.liga.kitchen.dto.request.CookCheckRequest;
import ru.liga.kitchen.dto.response.ApiError;
import ru.liga.kitchen.dto.response.CookCheckResponse;
import ru.liga.kitchen.service.impl.CookingCheckServiceImpl;

/**
 * REST-контроллер проверки возможности приготовления заказа.
 * Вызывается сервисом официантов через Feign.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/kitchen/orders")
@RequiredArgsConstructor
@Tag(name = "Проверка заказов", description = "Проверка возможности приготовления заказа кухней")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Validated
public class CookingCheckController {

    CookingCheckServiceImpl cookingCheckServiceImpl;

    /**
     * Проверка возможности приготовления заказа.
     *
     * @param request позиции заказа
     * @return результат проверки
     */
    @Operation(summary = "Проверить возможность приготовления заказа",
            description = "Определяет, может ли кухня приготовить все блюда заказа, и оценивает время приготовления")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Проверка выполнена (см. поле canCook)"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации запроса",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/check")
    public CookCheckResponse checkOrder(@Valid @RequestBody CookCheckRequest request) {
        log.info("POST /api/v1/kitchen/orders/check, позиций: {}", request.items().size());
        return cookingCheckServiceImpl.check(request);
    }
}
