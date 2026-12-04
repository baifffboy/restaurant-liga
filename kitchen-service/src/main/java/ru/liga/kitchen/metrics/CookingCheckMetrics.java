package ru.liga.kitchen.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

/**
 * Бизнес-метрики проверки заказов кухней. Доступны по адресу {@code /actuator/prometheus}:
 * {@code kitchen_order_checks_total{result="can_cook"|"cannot_cook"}} - количество проверок заказа
 * с результатом (кухня может или не может приготовить заказ).
 */
@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CookingCheckMetrics {

    private static final String CHECKS = "kitchen.order.checks";

    MeterRegistry registry;

    /**
     * Фиксирует результат проверки заказа.
     *
     * @param canCook {@code true}, если кухня может приготовить заказ
     */
    public void checkCompleted(boolean canCook) {
        Counter.builder(CHECKS)
                .description("Количество проверок заказов кухней")
                .tag("result", canCook ? "can_cook" : "cannot_cook")
                .register(registry)
                .increment();
    }
}