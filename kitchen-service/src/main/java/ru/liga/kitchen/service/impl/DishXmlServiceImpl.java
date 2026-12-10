package ru.liga.kitchen.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.oxm.XmlMappingException;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.stereotype.Service;
import ru.liga.kitchen.dto.response.DishResponse;
import ru.liga.kitchen.exception.InvalidDishXmlException;
import ru.liga.kitchen.mapper.DishXmlMapper;
import ru.liga.kitchen.service.DishService;
import ru.liga.kitchen.xml.DishXml;

import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.util.List;

/**
 * Работа с блюдами в формате XML: проверка документа по XSD, сохранение и выдача XML.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DishXmlServiceImpl {

    private final DishService dishService;
    private final DishXmlMapper dishXmlMapper;
    private final Jaxb2Marshaller marshaller;

    /**
     * Проверяет XML по XSD-схеме, сохраняет блюдо и возвращает сохранённое блюдо в виде XML.
     *
     * @param xml тело запроса
     * @return XML созданного блюда (с id)
     * @throws InvalidDishXmlException если документ не соответствует схеме
     */
    public String createDish(byte[] xml) {
        DishResponse created = dishService.createDish(dishXmlMapper.toCreateRequest(parse(xml)));
        log.info("Блюдо из XML сохранено: id={}", created.id());
        return toXml(created);
    }

    /**
     * Возвращает блюдо в виде XML, валидного относительно схемы.
     *
     * @param id идентификатор блюда
     * @return XML блюда
     */
    public String getDishXml(Long id) {
        return toXml(dishService.getDish(id));
    }

    /**
     * Разбирает XML и проверяет его по схеме.
     *
     * @param xml содержимое документа
     * @return блюдо, разобранное из документа
     * @throws InvalidDishXmlException если документ некорректен или нарушает схему
     */
    private DishXml parse(byte[] xml) {
        try {
            return (DishXml) marshaller.unmarshal(new StreamSource(new ByteArrayInputStream(xml)));
        } catch (XmlMappingException e) {
            throw new InvalidDishXmlException("XML-документ не соответствует схеме dish.xsd",
                    List.of(NestedExceptionUtils.getMostSpecificCause(e).getMessage()));
        }
    }

    /**
     * Формирует XML блюда, проверяя результат по схеме.
     *
     * @param response блюдо
     * @return XML-документ
     */
    private String toXml(DishResponse response) {
        StringWriter writer = new StringWriter();
        marshaller.marshal(dishXmlMapper.toXml(response), new StreamResult(writer));
        return writer.toString();
    }
}