package ru.liga.kitchen.typehandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * TypeHandler для преобразования {@code List<String>} в строку с разделителем {@code ","} и обратно.
 * Используется для хранения ингредиентов в колонке {@code dish_composition}.
 */
@MappedTypes(List.class)
public class StringListTypeHandler extends BaseTypeHandler<List<String>> {

    private static final String DELIMITER = ",";

    /**
     * Записывает список ингредиентов в {@link PreparedStatement} как строку через запятую.
     *
     * @param ps        {@link PreparedStatement}
     * @param i         индекс параметра
     * @param parameter список ингредиентов
     * @param jdbcType  JDBC-тип
     * @throws SQLException при ошибке записи
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setString(i, String.join(DELIMITER, parameter));
    }

    /**
     * Читает значение по имени колонки и разбирает на список.
     *
     * @param rs         {@link ResultSet}
     * @param columnName имя колонки
     * @return список ингредиентов
     * @throws SQLException при ошибке чтения
     */
    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parse(rs.getString(columnName));
    }

    /**
     * Читает значение по индексу колонки и разбирает на список.
     *
     * @param rs          {@link ResultSet}
     * @param columnIndex индекс колонки
     * @return список ингредиентов
     * @throws SQLException при ошибке чтения
     */
    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parse(rs.getString(columnIndex));
    }

    /**
     * Читает значение из {@link CallableStatement} и разбирает на список.
     *
     * @param cs          {@link CallableStatement}
     * @param columnIndex индекс колонки
     * @return список ингредиентов
     * @throws SQLException при ошибке чтения
     */
    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parse(cs.getString(columnIndex));
    }

    private List<String> parse(String value) {
        if (value == null || value.isBlank()) {
            return List.of();
        }
        return Arrays.stream(value.split(DELIMITER)).map(String::trim).toList();
    }
}
