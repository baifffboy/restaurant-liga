package ru.liga.kitchen.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import ru.liga.kitchen.dto.request.DishCreateRequest;
import ru.liga.kitchen.dto.request.DishUpdateRequest;
import ru.liga.kitchen.dto.response.DishResponse;
import ru.liga.kitchen.model.Dish;

/**
 * MapStruct-маппер между моделью {@link Dish} и DTO.
 */
@Mapper(componentModel = "spring")
public interface DishMapper {

    /**
     * Создаёт модель блюда из запроса на добавление.
     *
     * @param request запрос на добавление блюда
     * @return новая модель блюда (без идентификатора)
     */
    @Mapping(target = "id", ignore = true)
    Dish toModel(DishCreateRequest request);

    /**
     * Преобразует модель блюда в ответ API.
     *
     * @param dish модель блюда
     * @return ответ API
     */
    DishResponse toResponse(Dish dish);

    /**
     * Обновляет ингредиенты и время приготовления существующего блюда.
     * Идентификатор и название не изменяются.
     *
     * @param request запрос с новыми ингредиентами и временем приготовления
     * @param dish    обновляемая модель блюда
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "name", ignore = true)
    void updateModel(DishUpdateRequest request, @MappingTarget Dish dish);
}