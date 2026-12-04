package ru.liga.kitchen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.liga.kitchen.dto.request.DishCreateRequest;
import ru.liga.kitchen.dto.request.DishUpdateRequest;
import ru.liga.kitchen.dto.response.ApiError;
import ru.liga.kitchen.dto.response.DishResponse;
import ru.liga.kitchen.service.impl.DishServiceImpl;

/**
 * REST-контроллер складских данных блюд. Бизнес-логика находится в {@link DishServiceImpl}.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/kitchen/dishes")
@RequiredArgsConstructor
@Tag(name = "Блюда кухни", description = "Складские данные блюд: название, ингредиенты, время приготовления")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Validated
public class DishController {

    DishServiceImpl dishServiceImpl;

    /**
     * Получение складских данных блюда.
     *
     * @param id идентификатор блюда
     * @return данные блюда
     */
    @Operation(summary = "Получить складские данные блюда",
            description = "Возвращает название, ингредиенты и время приготовления блюда")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Блюдо найдено"),
            @ApiResponse(responseCode = "400", description = "Некорректный идентификатор",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Блюдо не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{id}")
    public DishResponse getDish(
            @Parameter(description = "Идентификатор блюда", example = "1")
            @PathVariable @Positive(message = "Идентификатор должен быть положительным числом") Long id) {
        log.info("GET /api/v1/kitchen/dishes/{}", id);
        return dishServiceImpl.getDish(id);
    }

    /**
     * Добавление информации о новом блюде.
     *
     * @param request данные блюда
     * @return созданное блюдо
     */
    @Operation(summary = "Добавить новое блюдо",
            description = "Добавляет название, ингредиенты и время приготовления нового блюда")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Блюдо создано"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации запроса",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Блюдо с таким названием уже существует",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DishResponse createDish(@Valid @RequestBody DishCreateRequest request) {
        log.info("POST /api/v1/kitchen/dishes, название=«{}»", request.name());
        return dishServiceImpl.createDish(request);
    }

    /**
     * Изменение информации о блюде.
     *
     * @param id      идентификатор блюда
     * @param request новые ингредиенты и время приготовления
     * @return обновлённое блюдо
     */
    @Operation(summary = "Изменить блюдо",
            description = "Изменяет ингредиенты и время приготовления существующего блюда")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Блюдо обновлено"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации запроса",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Блюдо не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PutMapping("/{id}")
    public DishResponse updateDish(
            @Parameter(description = "Идентификатор блюда", example = "1")
            @PathVariable @Positive(message = "Идентификатор должен быть положительным числом") Long id,
            @Valid @RequestBody DishUpdateRequest request) {
        log.info("PUT /api/v1/kitchen/dishes/{}", id);
        return dishServiceImpl.updateDish(id, request);
    }

    /**
     * Удаление информации о блюде.
     *
     * @param id идентификатор блюда
     */
    @Operation(summary = "Удалить блюдо", description = "Удаляет информацию о блюде из складских данных")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Блюдо удалено"),
            @ApiResponse(responseCode = "400", description = "Некорректный идентификатор",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Блюдо не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDish(
            @Parameter(description = "Идентификатор блюда", example = "1")
            @PathVariable @Positive(message = "Идентификатор должен быть положительным числом") Long id) {
        log.info("DELETE /api/v1/kitchen/dishes/{}", id);
        dishServiceImpl.deleteDish(id);
    }
}
