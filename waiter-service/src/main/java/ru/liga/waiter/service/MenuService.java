package ru.liga.waiter.service;

import ru.liga.waiter.dto.request.MenuItemRequest;
import ru.liga.waiter.dto.response.MenuItemResponse;
import ru.liga.waiter.dto.response.PageResponse;
import ru.liga.waiter.exception.MenuItemAlreadyExistsException;
import ru.liga.waiter.exception.MenuItemNotFoundException;

/**
 * Сервис работы с меню.
 */
public interface MenuService {

    /**
     * Возвращает страницу меню.
     *
     * @param page номер страницы (с нуля)
     * @param size размер страницы
     * @return страница позиций меню
     */
    PageResponse<MenuItemResponse> getMenu(int page, int size);

    /**
     * Создаёт позицию меню.
     *
     * @param request данные позиции
     * @return созданная позиция
     * @throws MenuItemAlreadyExistsException если позиция с таким названием уже есть
     */
    MenuItemResponse createMenuItem(MenuItemRequest request);

    /**
     * Изменяет позицию меню.
     *
     * @param id      идентификатор позиции
     * @param request новые данные
     * @return обновлённая позиция
     * @throws MenuItemNotFoundException      если позиция не найдена
     * @throws MenuItemAlreadyExistsException если новое название занято другой позицией
     */
    MenuItemResponse updateMenuItem(Long id, MenuItemRequest request);

    /**
     * Удаляет позицию меню.
     *
     * @param id идентификатор позиции
     * @throws MenuItemNotFoundException если позиция не найдена
     */
    void deleteMenuItem(Long id);
}
