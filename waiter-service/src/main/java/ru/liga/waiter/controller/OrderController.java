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
import ru.liga.waiter.dto.request.DraftOrderCreateRequest;
import ru.liga.waiter.dto.request.OrderCreateRequest;
import ru.liga.waiter.dto.request.OrderItemRequest;
import ru.liga.waiter.dto.request.OrderStatusUpdateRequest;
import ru.liga.waiter.dto.response.ApiError;
import ru.liga.waiter.dto.response.OrderResponse;
import ru.liga.waiter.dto.response.OrderStatusResponse;
import ru.liga.waiter.dto.response.PageResponse;
import ru.liga.waiter.model.OrderStatus;
import ru.liga.waiter.service.impl.OrderServiceImpl;

/**
 * REST-контроллер заказов. Бизнес-логика находится в {@link OrderServiceImpl}.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Заказы", description = "Создание заказов и управление их статусами")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Validated
public class OrderController {

    OrderServiceImpl orderServiceImpl;

    /**
     * Получение всех заказов с пагинацией.
     *
     * @param page номер страницы (с нуля)
     * @param size размер страницы
     * @return страница заказов
     */
    @Operation(summary = "Получить все заказы с пагинацией")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Страница заказов"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры пагинации",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping
    public PageResponse<OrderResponse> getOrders(
            @Parameter(description = "Номер страницы (с нуля)", example = "0")
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Номер страницы не может быть отрицательным") int page,
            @Parameter(description = "Размер страницы (1–100)", example = "10")
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Размер страницы должен быть не меньше 1")
            @Max(value = 100, message = "Размер страницы не может превышать 100") int size) {
        log.info("GET /api/v1/orders?page={}&size={}", page, size);
        return orderServiceImpl.getOrders(page, size);
    }

    /**
     * Получение заказов с определённым статусом.
     *
     * @param status статус заказа
     * @param page   номер страницы (с нуля)
     * @param size   размер страницы
     * @return страница заказов
     */
    @Operation(summary = "Получить заказы с определённым статусом")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Страница заказов"),
            @ApiResponse(responseCode = "400", description = "Неизвестный статус или некорректные параметры пагинации",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/status/{status}")
    public PageResponse<OrderResponse> getOrdersByStatus(
            @Parameter(description = "Статус заказа", example = "NEW")
            @PathVariable OrderStatus status,
            @Parameter(description = "Номер страницы (с нуля)", example = "0")
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Номер страницы не может быть отрицательным") int page,
            @Parameter(description = "Размер страницы (1–100)", example = "10")
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Размер страницы должен быть не меньше 1")
            @Max(value = 100, message = "Размер страницы не может превышать 100") int size) {
        log.info("GET /api/v1/orders/status/{}?page={}&size={}", status, page, size);
        return orderServiceImpl.getOrdersByStatus(status, page, size);
    }

    /**
     * Получение конкретного заказа.
     *
     * @param id идентификатор заказа
     * @return заказ
     */
    @Operation(summary = "Получить конкретный заказ")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Заказ найден"),
            @ApiResponse(responseCode = "400", description = "Некорректный идентификатор",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Заказ не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{id}")
    public OrderResponse getOrder(
            @Parameter(description = "Идентификатор заказа", example = "1")
            @PathVariable @Positive(message = "Идентификатор должен быть положительным числом") Long id) {
        log.info("GET /api/v1/orders/{}", id);
        return orderServiceImpl.getOrder(id);
    }

    /**
     * Создание нового заказа с валидацией и проверкой кухней.
     *
     * @param request данные заказа
     * @return созданный заказ
     */
    @Operation(summary = "Создать новый заказ",
            description = "Проверяет позиции по меню и через Feign спрашивает у кухни, можно ли приготовить заказ")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Заказ создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации запроса",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Позиция меню не найдена",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Кухня не может приготовить заказ",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "503", description = "Сервис кухни недоступен",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(@Valid @RequestBody OrderCreateRequest request) {
        log.info("POST /api/v1/orders, стол {}", request.tableNumber());
        return orderServiceImpl.createOrder(request);
    }

    /**
     * Получение статуса заказа.
     *
     * @param id идентификатор заказа
     * @return статус заказа
     */
    @Operation(summary = "Получить статус заказа")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Статус заказа"),
            @ApiResponse(responseCode = "400", description = "Некорректный идентификатор",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Заказ не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @GetMapping("/{id}/status")
    public OrderStatusResponse getOrderStatus(
            @Parameter(description = "Идентификатор заказа", example = "1")
            @PathVariable @Positive(message = "Идентификатор должен быть положительным числом") Long id) {
        log.info("GET /api/v1/orders/{}/status", id);
        return orderServiceImpl.getOrderStatus(id);
    }

    /**
     * Обновление статуса заказа.
     *
     * @param id      идентификатор заказа
     * @param request новый статус
     * @return статус заказа после обновления
     */
    @Operation(summary = "Обновить статус заказа",
            description = "Допустимые переходы: NEW → COOKING/CANCELLED, COOKING → READY/CANCELLED, READY → SERVED")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Статус обновлён"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации запроса",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Заказ не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Недопустимый переход между статусами",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PatchMapping("/{id}/status")
    public OrderStatusResponse updateOrderStatus(
            @Parameter(description = "Идентификатор заказа", example = "1")
            @PathVariable @Positive(message = "Идентификатор должен быть положительным числом") Long id,
            @Valid @RequestBody OrderStatusUpdateRequest request) {
        log.info("PATCH /api/v1/orders/{}/status -> {}", id, request.status());
        return orderServiceImpl.updateOrderStatus(id, request.status());
    }

    /**
     * Создание пустого заказа со статусом NEW.
     *
     * @param request номер стола и официант
     * @return созданный заказ
     */
    @Operation(summary = "Создать пустой заказ (без позиций)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Заказ создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации запроса",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/draft")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createDraftOrder(@Valid @RequestBody DraftOrderCreateRequest request) {
        log.info("POST /api/v1/orders/draft, стол {}", request.tableNumber());
        return orderServiceImpl.createDraftOrder(request);
    }

    /**
     * Добавление позиции меню в заказ (с синхронной проверкой блюда на кухне).
     *
     * @param id      номер заказа
     * @param request позиция меню и количество
     * @return заказ с позициями
     */
    @Operation(summary = "Добавить позицию в заказ",
            description = "Перед добавлением синхронно (Feign) проверяет на кухне наличие блюда по dishName")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Позиция добавлена"),
            @ApiResponse(responseCode = "404", description = "Заказ или позиция меню не найдены",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Блюда нет на кухне или заказ уже подтверждён",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "503", description = "Сервис кухни недоступен",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{id}/positions")
    public OrderResponse addPosition(
            @PathVariable @Positive(message = "Идентификатор должен быть положительным числом") Long id,
            @Valid @RequestBody OrderItemRequest request) {
        log.info("POST /api/v1/orders/{}/positions, menuItemId={}", id, request.menuItemId());
        return orderServiceImpl.addPosition(id, request);
    }

    /**
     * Подтверждение заказа и отправка его на кухню через Kafka.
     *
     * @param id номер заказа
     * @return статус CONFIRMED
     */
    @Operation(summary = "Подтвердить заказ и отправить на кухню (Kafka, XML)")
    @ApiResponses({
            @ApiResponse(responseCode = "202", description = "Заказ подтверждён и отправлен на кухню"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Заказ пустой или уже подтверждён",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PostMapping("/{id}/confirm")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public OrderStatusResponse confirmOrder(
            @PathVariable @Positive(message = "Идентификатор должен быть положительным числом") Long id) {
        log.info("POST /api/v1/orders/{}/confirm", id);
        return orderServiceImpl.confirmOrder(id);
    }
}