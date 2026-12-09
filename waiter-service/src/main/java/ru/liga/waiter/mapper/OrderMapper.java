package ru.liga.waiter.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.liga.waiter.dto.kitchen.KitchenCheckItem;
import ru.liga.waiter.dto.response.OrderItemResponse;
import ru.liga.waiter.dto.response.OrderResponse;
import ru.liga.waiter.dto.response.OrderStatusResponse;
import ru.liga.waiter.model.MenuItem;
import ru.liga.waiter.model.Order;
import ru.liga.waiter.model.OrderItem;

import java.util.List;

/**
 * MapStruct-маппер между моделями заказа, DTO API и DTO сервиса кухни.
 */
@Mapper(componentModel = "spring")
public interface OrderMapper {

    /**
     * Преобразует заказ в ответ API.
     *
     * @param order модель заказа
     * @return ответ API
     */
    OrderResponse toResponse(Order order);

    /**
     * Преобразует список заказов в список ответов API.
     *
     * @param orders список моделей заказов
     * @return список ответов API
     */
    List<OrderResponse> toResponseList(List<Order> orders);

    /**
     * Преобразует позицию заказа в ответ API.
     *
     * @param item модель позиции заказа
     * @return ответ API
     */
    OrderItemResponse toItemResponse(OrderItem item);

    /**
     * Формирует ответ со статусом заказа.
     *
     * @param order модель заказа
     * @return идентификатор заказа и его текущий статус
     */
    @Mapping(target = "orderId", source = "id")
    OrderStatusResponse toStatusResponse(Order order);

    /**
     * Создаёт позицию заказа. Поля {@code dishName} и {@code price} берутся из меню
     * и не персистятся — при следующем чтении будут вычислены через {@code @Formula}.
     *
     * @param menuItem позиция меню
     * @param quantity количество порций
     * @return позиция заказа
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "menuItemId", source = "menuItem.id")
    @Mapping(target = "dishName", source = "menuItem.name")
    @Mapping(target = "price", source = "menuItem.price")
    @Mapping(target = "quantity", source = "quantity")
    OrderItem toOrderItem(MenuItem menuItem, Integer quantity);

    /**
     * Преобразует позицию заказа в позицию запроса к сервису кухни.
     *
     * @param item модель позиции заказа
     * @return позиция запроса к сервису кухни
     */
    KitchenCheckItem toKitchenItem(OrderItem item);

    /**
     * Преобразует позиции заказа в позиции запроса к сервису кухни.
     *
     * @param items список моделей позиций заказа
     * @return список позиций запроса к сервису кухни
     */
    List<KitchenCheckItem> toKitchenItems(List<OrderItem> items);
}