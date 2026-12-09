package ru.liga.waiter.repository;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Вспомогательный класс для постраничной выборки из коллекций-заглушек.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class PageSlicer {

    /**
     * Возвращает страницу из отсортированного списка.
     *
     * @param sorted полный отсортированный список
     * @param page   номер страницы (с нуля)
     * @param size   размер страницы
     * @param <T>    тип элементов
     * @return элементы запрошенной страницы (пустой список, если страница за пределами данных)
     */
    static <T> List<T> slice(List<T> sorted, int page, int size) {
        long from = (long) page * size;
        if (from >= sorted.size()) {
            return List.of();
        }
        int to = (int) Math.min(from + size, sorted.size());
        return List.copyOf(sorted.subList((int) from, to));
    }
}
