package ru.liga.waiter.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;

/**
 * Позиция меню. Хранится в таблице {@code menu}.
 * Поле {@code description} в схеме отсутствует и в БД не персистится.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "menu")
public class MenuItem {

    /**
     * Идентификатор позиции (первичный ключ, генерируется БД).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    Long id;

    /**
     * Уникальное название блюда (колонка {@code dish_name}).
     */
    @Column(name = "dish_name", nullable = false, length = 255)
    String name;

    /**
     * Описание блюда. В схеме БД колонки нет — поле не персистится.
     */
    @Transient
    String description;

    /**
     * Цена блюда (колонка {@code dish_cost}).
     */
    @Column(name = "dish_cost", nullable = false, precision = 10, scale = 2)
    BigDecimal price;
}