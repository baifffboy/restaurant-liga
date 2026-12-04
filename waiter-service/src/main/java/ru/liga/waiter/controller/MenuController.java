package ru.liga.waiter.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.liga.waiter.dto.request.MenuItemRequest;
import ru.liga.waiter.dto.response.ApiError;
import ru.liga.waiter.dto.response.MenuItemResponse;
import ru.liga.waiter.dto.response.PageResponse;
import ru.liga.waiter.service.impl.MenuServiceImpl;

/**
 * REST-контроллер меню. Бизнес-логика находится в {@link MenuServiceImpl}.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/menu")
@RequiredArgsConstructor
@Tag(name = "Меню", description = "Управление позициями меню")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Validated
public class MenuController {

    MenuServiceImpl menuServiceImpl;

    /**
     * Получение меню с пагинацией.
     *
     * @param page номер страницы (с нуля)
     * @param size размер страницы
     * @return страница позиций меню
     */
    @Operation(summary = "Получить меню с пагинацией")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Страница меню"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры пагинации",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping
    public PageResponse<MenuItemResponse> getMenu(
            @Parameter(description = "Номер страницы (с нуля)", example = "0")
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Номер страницы не может быть отрицательным") int page,
            @Parameter(description = "Размер страницы (1–100)", example = "10")
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Размер страницы должен быть не меньше 1")
            @Max(value = 100, message = "Размер страницы не может превышать 100") int size) {
        log.info("GET /api/v1/menu?page={}&size={}", page, size);
        return menuServiceImpl.getMenu(page, size);
    }

    /**
     * Создание позиции меню.
     *
     * @param request данные позиции
     * @return созданная позиция
     */
    @Operation(summary = "Создать позицию меню")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Позиция создана"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации запроса",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Позиция с таким названием уже существует",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItemResponse createMenuItem(@Valid @RequestBody MenuItemRequest request) {
        log.info("POST /api/v1/menu, название=«{}»", request.name());
        return menuServiceImpl.createMenuItem(request);
    }

    /**
     * Изменение позиции меню.
     *
     * @param id      идентификатор позиции
     * @param request новые данные
     * @return обновлённая позиция
     */
    @Operation(summary = "Изменить позицию меню")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Позиция обновлена"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации запроса",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Позиция не найдена",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Название занято другой позицией",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}")
    public MenuItemResponse updateMenuItem(
            @Parameter(description = "Идентификатор позиции меню", example = "1")
            @PathVariable @Positive(message = "Идентификатор должен быть положительным числом") Long id,
            @Valid @RequestBody MenuItemRequest request) {
        log.info("PUT /api/v1/menu/{}", id);
        return menuServiceImpl.updateMenuItem(id, request);
    }

    /**
     * Удаление позиции меню.
     *
     * @param id идентификатор позиции
     */
    @Operation(summary = "Удалить позицию меню")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Позиция удалена"),
            @ApiResponse(responseCode = "400", description = "Некорректный идентификатор",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Позиция не найдена",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMenuItem(
            @Parameter(description = "Идентификатор позиции меню", example = "1")
            @PathVariable @Positive(message = "Идентификатор должен быть положительным числом") Long id) {
        log.info("DELETE /api/v1/menu/{}", id);
        menuServiceImpl.deleteMenuItem(id);
    }
}
