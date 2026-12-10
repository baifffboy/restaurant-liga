package ru.liga.kitchen.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.liga.kitchen.dto.request.DishCreateRequest;
import ru.liga.kitchen.dto.response.DishResponse;
import ru.liga.kitchen.xml.DishXml;

/**
 * MapStruct-маппер между XML-представлением блюда {@link DishXml} и DTO.
 */
@Mapper(componentModel = "spring")
public interface DishXmlMapper {

    /**
     * Преобразует блюдо из XML-документа в запрос на добавление. Атрибут {@code id} документа игнорируется.
     *
     * @param dishXml блюдо, разобранное из XML
     * @return запрос на добавление блюда
     */
    @Mapping(target = "ingredients", source = "ingredient")
    DishCreateRequest toCreateRequest(DishXml dishXml);

    /**
     * Преобразует ответ API в XML-представление блюда.
     *
     * @param response ответ API
     * @return блюдо для формирования XML
     */
    @Mapping(target = "ingredient", source = "ingredients")
    DishXml toXml(DishResponse response);
}