package ru.liga.waiter.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;
import ru.liga.waiter.model.OrderStatus;

import java.math.BigDecimal;

/**
 * Бизнес-метрики заказов. Доступны в Prometheus-формате по адресу {@code /actuator/prometheus}.
 *
 * <ul>
 *   <li>{@code waiter_orders_created_total} - количество созданных заказов;</li>
 *   <li>{@code waiter_orders_amount_rub} - распределение сумм созданных заказов (количество, сумма, максимум);</li>
 *   <li>{@code waiter_orders_rejected_total{reason}} - заказы, которые не удалось создать, с причиной отказа;</li>
 *   <li>{@code waiter_orders_status_changes_total{status}} - смены статуса заказа по новому статусу.</li>
 * </ul>
 */
@Component
public class OrderMetrics {

    private static final String CREATED = "waiter.orders.created";
    private static final String AMOUNT = "waiter.orders.amount";
    private static final String REJECTED = "waiter.orders.rejected";
    private static final String STATUS_CHANGES = "waiter.orders.status.changes";

    private final MeterRegistry registry;
    private final Counter createdCounter;
    private final DistributionSummary amountSummary;

    /**
     * Регистрирует метрики заказов в реестре Micrometer.
     *
     * @param registry реестр метрик
     */
    public OrderMetrics(MeterRegistry registry) {
        this.registry = registry;
        this.createdCounter = Counter.builder(CREATED)
                .description("Количество успешно созданных заказов")
                .register(registry);
        this.amountSummary = DistributionSummary.builder(AMOUNT)
                .description("Суммы созданных заказов")
                .baseUnit("rub")
                .register(registry);
    }

    /**
     * Фиксирует успешно созданный заказ.
     *
     * @param totalPrice итоговая стоимость заказа
     */
    public void orderCreated(BigDecimal totalPrice) {
        createdCounter.increment();
        amountSummary.record(totalPrice.doubleValue());
    }

    /**
     * Фиксирует заказ, который не удалось создать.
     *
     * @param reason причина отказа
     */
    public void orderRejected(RejectionReason reason) {
        Counter.builder(REJECTED)
                .description("Количество заказов, которые не удалось создать")
                .tag("reason", reason.getTag())
                .register(registry)
                .increment();
    }

    /**
     * Фиксирует смену статуса заказа.
     *
     * @param newStatus новый статус заказа
     */
    public void orderStatusChanged(OrderStatus newStatus) {
        Counter.builder(STATUS_CHANGES)
                .description("Количество смен статуса заказов")
                .tag("status", newStatus.getTag())
                .register(registry)
                .increment();
    }
}
