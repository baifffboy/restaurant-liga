package ru.liga.kitchen.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.liga.kitchen.dto.response.ApiError;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Глобальный обработчик исключений: преобразует ошибки в единый формат {@link ApiError}.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Блюдо не найдено (404).
     */
    @ExceptionHandler(DishNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(DishNotFoundException ex, HttpServletRequest request) {
        log.warn("Не найдено [{}]: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of());
    }

    /**
     * Блюдо уже существует (409).
     */
    @ExceptionHandler(DishAlreadyExistsException.class)
    public ResponseEntity<ApiError> handleConflict(DishAlreadyExistsException ex, HttpServletRequest request) {
        log.warn("Конфликт [{}]: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getMessage(), request, List.of());
    }

    /**
     * Ошибки валидации тела запроса (400).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleBodyValidation(MethodArgumentNotValidException ex,
                                                         HttpServletRequest request) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .sorted()
                .toList();
        log.warn("Ошибка валидации тела запроса [{}]: {}", request.getRequestURI(), details);
        return build(HttpStatus.BAD_REQUEST, "Ошибка валидации запроса", request, details);
    }

    /**
     * Ошибки валидации параметров метода: path-переменные и query-параметры (400).
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiError> handleParamValidation(HandlerMethodValidationException ex,
                                                          HttpServletRequest request) {
        List<String> details = ex.getAllErrors().stream()
                .map(error -> error.getDefaultMessage())
                .filter(Objects::nonNull)
                .toList();
        log.warn("Ошибка валидации параметров [{}]: {}", request.getRequestURI(), details);
        return build(HttpStatus.BAD_REQUEST, "Ошибка валидации параметров запроса", request, details);
    }

    /**
     * Некорректный JSON или пустое тело запроса (400).
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex,
                                                     HttpServletRequest request) {
        log.warn("Нечитаемое тело запроса [{}]: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, "Тело запроса отсутствует или содержит некорректный JSON",
                request, List.of());
    }

    /**
     * Параметр запроса не удалось привести к нужному типу (400).
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                       HttpServletRequest request) {
        String message = "Параметр «" + ex.getName() + "» имеет недопустимое значение: " + ex.getValue();
        Class<?> requiredType = ex.getRequiredType();
        if (requiredType != null && requiredType.isEnum()) {
            message += ". Допустимые значения: " + Arrays.toString(requiredType.getEnumConstants());
        }
        log.warn("Неверный тип параметра [{}]: {}", request.getRequestURI(), message);
        return build(HttpStatus.BAD_REQUEST, message, request, List.of());
    }

    /**
     * Нарушение ограничений параметров метода (400).
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(ConstraintViolationException ex,
                                                              HttpServletRequest request) {
        List<String> details = ex.getConstraintViolations().stream()
                .map(violation -> violation.getMessage())
                .sorted()
                .toList();
        log.warn("Нарушены ограничения параметров [{}]: {}", request.getRequestURI(), details);
        return build(HttpStatus.BAD_REQUEST, "Ошибка валидации параметров запроса", request, details);
    }

    /**
     * Все остальные ошибки. Стандартные ошибки Spring MVC (404 для неизвестного пути, 405 и т.п.)
     * сохраняют свой статус, неожиданные ошибки превращаются в 500.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception ex, HttpServletRequest request) {
        if (ex instanceof ErrorResponse errorResponse) {
            log.warn("Ошибка запроса [{}]: {}", request.getRequestURI(), ex.getMessage());
            ResponseEntity<ApiError> response = build(errorResponse.getStatusCode(),
                    errorResponse.getBody().getDetail(), request, List.of());
            return ResponseEntity.status(response.getStatusCode())
                    .headers(errorResponse.getHeaders())
                    .body(response.getBody());
        }
        log.error("Непредвиденная ошибка [{}]", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка сервера", request, List.of());
    }

    /**
     * XML блюда не соответствует XSD-схеме (400).
     */
    @ExceptionHandler(InvalidDishXmlException.class)
    public ResponseEntity<ApiError> handleInvalidXml(InvalidDishXmlException ex, HttpServletRequest request) {
        log.warn("Невалидный XML [{}]: {}", request.getRequestURI(), ex.getErrors());
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request, ex.getErrors());
    }

    /**
     * Заказ кухни не найден — 404.
     *
     * @param ex      исключение
     * @param request запрос
     * @return ответ с ошибкой
     */
    @ExceptionHandler(KitchenOrderNotFoundException.class)
    public ResponseEntity<ApiError> handleOrderNotFound(KitchenOrderNotFoundException ex, HttpServletRequest request) {
        log.warn("Заказ не найден [{}]: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of());
    }

    /**
     * Недопустимая смена статуса заказа кухни — 409.
     *
     * @param ex      исключение
     * @param request запрос
     * @return ответ с ошибкой
     */
    @ExceptionHandler(InvalidKitchenOrderStatusException.class)
    public ResponseEntity<ApiError> handleOrderStatus(InvalidKitchenOrderStatusException ex,
                                                      HttpServletRequest request) {
        log.warn("Недопустимый статус [{}]: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.CONFLICT, ex.getMessage(), request, List.of());
    }

    private ResponseEntity<ApiError> build(HttpStatusCode status, String message,
                                           HttpServletRequest request, List<String> details) {
        HttpStatus resolved = HttpStatus.resolve(status.value());
        String reason = resolved != null ? resolved.getReasonPhrase() : String.valueOf(status.value());
        ApiError body = new ApiError(Instant.now(), status.value(), reason, message,
                request.getRequestURI(), details);
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(body);
    }
}
