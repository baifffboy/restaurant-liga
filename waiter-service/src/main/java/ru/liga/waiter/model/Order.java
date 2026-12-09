package ru.liga.waiter.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.liga.waiter.converter.IntegerToStringConverter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Заказ клиента. Хранится в таблице {@code waiter_order}.
 * Поля {@code comment}, {@code estimatedCookingMinutes}, {@code updatedAt} в схеме отсутствуют
 * и в БД не персистятся — теряются при повторной загрузке из БД.
 * Поле {@code totalPrice} вычисляется из позиций заказа.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "waiter_order")
public class Order {

    /**
     * Идентификатор заказа (колонка {@code order_no}).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_no")
    Long id;

    /**
     * Номер стола (колонка {@code table_no}, в БД VARCHAR — конвертируется в Integer).
     */
    @Convert(converter = IntegerToStringConverter.class)
    @Column(name = "table_no", nullable = false, length = 255)
    Integer tableNumber;

    /**
     * Идентификатор официанта (колонка {@code waiter_id}, NOT NULL, FK на waiter_account).
     */
    @Column(name = "waiter_id", nullable = false)
    Long waiterId;

    /**
     * Позиции заказа (таблица {@code order_positions}).
     */
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "order_no", nullable = false)
    List<OrderItem> items;

    /**
     * Текущий статус заказа.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 255)
    OrderStatus status;

    /**
     * Время создания заказа (колонка {@code create_dttm}).
     */
    @Column(name = "create_dttm", nullable = false)
    Instant createdAt;

    /**
     * Комментарий к заказу. В схеме БД колонки нет — не персистится.
     */
    @Transient
    String comment;

    /**
     * Ориентировочное время приготовления, мин. В схеме БД колонки нет — не персистится.
     */
    @Transient
    Integer estimatedCookingMinutes;

    /**
     * Время последнего изменения. В схеме БД колонки нет — не персистится.
     */
    @Transient
    Instant updatedAt;

    /**
     * Итоговая стоимость заказа. Вычисляется из позиций; в БД не хранится.
     *
     * @return сумма стоимостей всех позиций или {@link BigDecimal#ZERO}, если позиций нет
     */
    public BigDecimal getTotalPrice() {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .filter(item -> item.getPrice() != null)
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}