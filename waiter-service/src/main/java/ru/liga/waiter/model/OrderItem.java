package ru.liga.waiter.model;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Formula;

import java.math.BigDecimal;

/**
 * Позиция заказа. Хранится в таблице {@code order_positions}.
 * Поля {@code dishName} и {@code price} в схеме отсутствуют — вычисляются подзапросом
 * к таблице {@code menu} через {@link Formula} (значения не являются снапшотом на момент заказа).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "order_positions")
public class OrderItem {

    /**
     * Идентификатор записи (колонка {@code composition_id}).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "composition_id")
    Long id;

    /**
     * Идентификатор позиции меню (колонка {@code menu_position_id}).
     */
    @Column(name = "menu_position_id", nullable = false)
    Long menuItemId;

    /**
     * Название блюда, вычисляемое подзапросом к таблице {@code menu}.
     */
    @Formula("(SELECT m.dish_name FROM menu m WHERE m.id = menu_position_id)")
    String dishName;

    /**
     * Цена одной порции, вычисляемая подзапросом к таблице {@code menu}.
     */
    @Formula("(SELECT m.dish_cost FROM menu m WHERE m.id = menu_position_id)")
    BigDecimal price;

    /**
     * Количество порций (колонка {@code dish_num}).
     */
    @Column(name = "dish_num", nullable = false)
    Integer quantity;
}