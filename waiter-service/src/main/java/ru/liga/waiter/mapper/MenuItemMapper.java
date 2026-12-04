package ru.liga.waiter.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.liga.waiter.dto.request.MenuItemRequest;
import ru.liga.waiter.dto.response.MenuItemResponse;
import ru.liga.waiter.model.MenuItem;

import java.util.List;

/**
 * MapStruct-маппер между моделью {@link MenuItem} и DTO.
 */
@Mapper(componentModel = "spring")
public interface MenuItemMapper {

    /**
     * Создаёт модель позиции меню из запроса.
     *
     * @param request запрос на создание или изменение позиции меню
     * @return новая модель позиции меню (без идентификатора)
     */
    @Mapping(target = "id", ignore = true)
    MenuItem toModel(MenuItemRequest request);

    /**
     * Преобразует модель позиции меню в ответ API.
     *
     * @param item модель позиции меню
     * @return ответ API
     */
    MenuItemResponse toResponse(MenuItem item);

    /**
     * Преобразует список моделей в список ответов API.
     *
     * @param items список моделей позиций меню
     * @return список ответов API
     */
    List<MenuItemResponse> toResponseList(List<MenuItem> items);

    /**
     * Обновляет существующую позицию меню данными из запроса. Идентификатор не изменяется.
     *
     * @param request запрос с новыми данными
     * @param item    обновляемая модель позиции меню
     */
    @Mapping(target = "id", ignore = true)
    void updateModel(MenuItemRequest request, @MappingTarget MenuItem item);
}