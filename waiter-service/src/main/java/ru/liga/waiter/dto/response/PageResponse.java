package ru.liga.waiter.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * Страница результатов.
 *
 * @param content       элементы страницы
 * @param page          номер страницы (с нуля)
 * @param size          запрошенный размер страницы
 * @param totalElements общее количество элементов
 * @param totalPages    общее количество страниц
 * @param <T>           тип элементов
 */
@Schema(description = "Страница результатов")
public record PageResponse<T>(

        @Schema(description = "Элементы страницы")
        List<T> content,

        @Schema(description = "Номер страницы (с нуля)", example = "0")
        int page,

        @Schema(description = "Размер страницы", example = "10")
        int size,

        @Schema(description = "Общее количество элементов", example = "42")
        long totalElements,

        @Schema(description = "Общее количество страниц", example = "5")
        int totalPages
) {

    /**
     * Создаёт страницу и вычисляет общее количество страниц.
     *
     * @param content       элементы страницы
     * @param page          номер страницы (с нуля)
     * @param size          размер страницы
     * @param totalElements общее количество элементов
     * @param <T>           тип элементов
     * @return страница результатов
     */
    public static <T> PageResponse<T> of(List<T> content, int page, int size, long totalElements) {
        int totalPages = size > 0 ? (int) Math.ceil((double) totalElements / size) : 0;
        return new PageResponse<>(content, page, size, totalElements, totalPages);
    }
}
