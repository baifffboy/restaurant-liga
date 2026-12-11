package ru.liga.kitchen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.liga.kitchen.dto.response.ApiError;
import ru.liga.kitchen.dto.response.KitchenOrderStatusResponse;
import ru.liga.kitchen.service.impl.KitchenOrderServiceImpl;

/**
 * REST-контроллер повара: взять заказ в работу и завершить его.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/kitchen/orders")
@RequiredArgsConstructor
@Validated
@Tag(name = "Заказы кухни", description = "Работа повара с заказами, пришедшими из Kafka")
public class KitchenOrderController {

    private final KitchenOrderServiceImpl kitchenOrderService;

    /**
     * Взять заказ в работу.
     *
     * @param orderNo номер заказа официанта
     * @return статус IN_WORK
     */
    @Operation(summary = "Взять заказ в работу (CREATED -> IN_WORK)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Заказ взят в работу"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Недопустимый статус",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PatchMapping("/{orderNo}/start")
    public KitchenOrderStatusResponse start(
            @PathVariable @Positive(message = "Номер заказа должен быть положительным") Long orderNo) {
        log.info("PATCH /api/v1/kitchen/orders/{}/start", orderNo);
        return kitchenOrderService.startCooking(orderNo);
    }

    /**
     * Завершить заказ и сообщить официанту о готовности.
     *
     * @param orderNo номер заказа официанта
     * @return статус DONE
     */
    @Operation(summary = "Завершить заказ (IN_WORK -> DONE) и отправить сообщение официанту")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Заказ выполнен"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Недопустимый статус",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    @PatchMapping("/{orderNo}/complete")
    public KitchenOrderStatusResponse complete(
            @PathVariable @Positive(message = "Номер заказа должен быть положительным") Long orderNo) {
        log.info("PATCH /api/v1/kitchen/orders/{}/complete", orderNo);
        return kitchenOrderService.completeOrder(orderNo);
    }
}