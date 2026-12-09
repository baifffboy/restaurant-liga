package ru.liga.waiter.converter;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Конвертер между {@link Integer} (в модели/API) и {@link String} (в колонке {@code table_no} VARCHAR).
 * Нужен из-за несоответствия типа в существующей схеме БД и API.
 */
@Converter(autoApply = false)
public class IntegerToStringConverter implements AttributeConverter<Integer, String> {

    /**
     * Преобразует {@link Integer} в строку для записи в БД.
     *
     * @param attribute значение из модели
     * @return строковое значение для БД
     */
    @Override
    public String convertToDatabaseColumn(Integer attribute) {
        return attribute == null ? null : attribute.toString();
    }

    /**
     * Преобразует строку из БД в {@link Integer} для модели.
     *
     * @param dbData значение из БД
     * @return целочисленное значение для модели
     */
    @Override
    public Integer convertToEntityAttribute(String dbData) {
        return dbData == null ? null : Integer.parseInt(dbData);
    }
}