package ru.liga.waiter.service;

import ru.liga.waiter.dto.request.OrderCreateRequest;
import ru.liga.waiter.dto.response.OrderResponse;
import ru.liga.waiter.dto.response.OrderStatusResponse;
import ru.liga.waiter.dto.response.PageResponse;
import ru.liga.waiter.exception.*;
import ru.liga.waiter.model.OrderStatus;

/**
 * Сервис работы с заказами.
 */
public interface OrderService {

    /**
     * Возвращает страницу всех заказов.
     *
     * @param page номер страницы (с нуля)
     * @param size размер страницы
     * @return страница заказов
     */
    PageResponse<OrderResponse> getOrders(int page, int size);

    /**
     * Возвращает страницу заказов с указанным статусом.
     *
     * @param status статус заказа
     * @param page   номер страницы (с нуля)
     * @param size   размер страницы
     * @return страница заказов
     */
    PageResponse<OrderResponse> getOrdersByStatus(OrderStatus status, int page, int size);

    /**
     * Возвращает заказ по идентификатору.
     *
     * @param id идентификатор заказа
     * @return заказ
     * @throws OrderNotFoundException если заказ не найден
     */
    OrderResponse getOrder(Long id);

    /**
     * Создаёт заказ: проверяет позиции по меню, спрашивает у кухни (через Feign), можно ли приготовить заказ,
     * рассчитывает стоимость и сохраняет заказ со статусом {@link OrderStatus#NEW}.
     *
     * @param request данные заказа
     * @return созданный заказ
     * @throws MenuItemNotFoundException          если позиция меню не найдена
     * @throws OrderCannotBeCookedException       если кухня не может приготовить заказ
     * @throws KitchenServiceUnavailableException если сервис кухни недоступен
     */
    OrderResponse createOrder(OrderCreateRequest request);

    /**
     * Возвращает статус заказа.
     *
     * @param id идентификатор заказа
     * @return статус заказа
     * @throws OrderNotFoundException если заказ не найден
     */
    OrderStatusResponse getOrderStatus(Long id);

    /**
     * Обновляет статус заказа с проверкой допустимости перехода.
     *
     * @param id        идентификатор заказа
     * @param newStatus новый статус
     * @return статус заказа после обновления
     * @throws OrderNotFoundException                если заказ не найден
     * @throws InvalidOrderStatusTransitionException если переход недопустим
     */
    OrderStatusResponse updateOrderStatus(Long id, OrderStatus newStatus);
}
