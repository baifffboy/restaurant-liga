package ru.liga.kitchen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import ru.liga.kitchen.dto.response.ApiError;
import ru.liga.kitchen.service.impl.DishXmlServiceImpl;

/**
 * REST-контроллер для обмена блюдами в формате XML (схема {@code xsd/dish.xsd}).
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/kitchen/dishes/xml")
@RequiredArgsConstructor
@Tag(name = "Блюда кухни (XML)", description = "Загрузка и выдача блюд в формате XML по XSD-схеме")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Validated
public class DishXmlController {

    DishXmlServiceImpl dishXmlService;

    /**
     * Принимает XML блюда, проверяет его по XSD и сохраняет в БД.
     *
     * @param body XML-документ блюда
     * @return XML сохранённого блюда
     */
    @Operation(summary = "Добавить блюдо из XML",
            description = "Принимает XML по схеме dish.xsd. Невалидный документ отклоняется с описанием ошибок")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Блюдо создано"),
            @ApiResponse(responseCode = "400", description = "XML не соответствует схеме",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Блюдо с таким названием уже существует",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping(consumes = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_XML_VALUE},
            produces = "application/xml;charset=UTF-8")
    @ResponseStatus(HttpStatus.CREATED)
    public String createDish(@RequestBody(required = false) byte[] body) {
        return dishXmlService.createDish(body);
    }

    /**
     * Возвращает блюдо в виде валидного XML.
     *
     * @param id идентификатор блюда
     * @return XML блюда
     */
    @Operation(summary = "Получить блюдо в виде XML")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Блюдо найдено"),
            @ApiResponse(responseCode = "404", description = "Блюдо не найдено",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping(value = "/{id}", produces = "application/xml;charset=UTF-8")
    public String getDish(
            @PathVariable @Positive(message = "Идентификатор должен быть положительным числом") Long id) {
        return dishXmlService.getDishXml(id);
    }
}