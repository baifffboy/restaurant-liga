package ru.liga.waiter.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.liga.waiter.model.OrderStatus;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit-тесты бизнес-метрик {@link OrderMetrics} на реестре {@link SimpleMeterRegistry}.
 */
class OrderMetricsTest {

    private MeterRegistry registry;
    private OrderMetrics orderMetrics;

    @BeforeEach
    void setUp() {
        registry = new SimpleMeterRegistry();
        orderMetrics = new OrderMetrics(registry);
    }

    @Test
    @DisplayName("orderCreated: увеличивает счётчик заказов и записывает сумму")
    void orderCreatedCountsOrderAndAmount() {
        orderMetrics.orderCreated(new BigDecimal("500.50"));
        orderMetrics.orderCreated(new BigDecimal("100.00"));

        assertThat(registry.get("waiter.orders.created").counter().count()).isEqualTo(2.0);
        assertThat(registry.get("waiter.orders.amount").summary().count()).isEqualTo(2);
        assertThat(registry.get("waiter.orders.amount").summary().totalAmount()).isEqualTo(600.5);
    }

    @Test
    @DisplayName("orderRejected: считает отказы отдельно по причинам")
    void orderRejectedCountsByReason() {
        orderMetrics.orderRejected(RejectionReason.CANNOT_BE_COOKED);
        orderMetrics.orderRejected(RejectionReason.CANNOT_BE_COOKED);
        orderMetrics.orderRejected(RejectionReason.KITCHEN_UNAVAILABLE);

        assertThat(registry.get("waiter.orders.rejected").tag("reason", "cannot_be_cooked")
                .counter().count()).isEqualTo(2.0);
        assertThat(registry.get("waiter.orders.rejected").tag("reason", "kitchen_unavailable")
                .counter().count()).isEqualTo(1.0);
    }

    @Test
    @DisplayName("orderStatusChanged: считает смены статуса по новому статусу")
    void orderStatusChangedCountsByStatus() {
        orderMetrics.orderStatusChanged(OrderStatus.COOKING);
        orderMetrics.orderStatusChanged(OrderStatus.COOKING);
        orderMetrics.orderStatusChanged(OrderStatus.READY);

        assertThat(registry.get("waiter.orders.status.changes").tag("status", OrderStatus.COOKING.getTag())
                .counter().count()).isEqualTo(2.0);
        assertThat(registry.get("waiter.orders.status.changes").tag("status", OrderStatus.READY.getTag())
                .counter().count()).isEqualTo(1.0);
    }
}