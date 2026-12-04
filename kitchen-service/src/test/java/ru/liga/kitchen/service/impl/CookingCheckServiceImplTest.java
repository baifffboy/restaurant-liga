package ru.liga.kitchen.service.impl;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.liga.kitchen.dto.request.CookCheckItemRequest;
import ru.liga.kitchen.dto.request.CookCheckRequest;
import ru.liga.kitchen.dto.response.CookCheckResponse;
import ru.liga.kitchen.dto.response.UnavailableDishResponse;
import ru.liga.kitchen.metrics.CookingCheckMetrics;
import ru.liga.kitchen.model.Dish;
import ru.liga.kitchen.repository.DishRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Unit-тесты {@link CookingCheckServiceImpl}: репозиторий заменён моком, метрики пишутся в {@link SimpleMeterRegistry}.
 */
@ExtendWith(MockitoExtension.class)
class CookingCheckServiceImplTest {

    @Mock
    DishRepository dishRepository;

    private MeterRegistry meterRegistry;
    private CookingCheckServiceImpl cookingCheckService;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        cookingCheckService = new CookingCheckServiceImpl(dishRepository, new CookingCheckMetrics(meterRegistry));
    }

    @Test
    @DisplayName("check: все блюда есть на кухне, время заказа равно максимальному времени блюда")
    void checkReturnsMaxCookingTimeWhenAllDishesExist() {
        when(dishRepository.findByName("Пицца Маргарита"))
                .thenReturn(Optional.of(new Dish(1L, "Пицца Маргарита", List.of("Тесто"), 15)));
        when(dishRepository.findByName("Борщ"))
                .thenReturn(Optional.of(new Dish(2L, "Борщ", List.of("Свёкла"), 20)));
        CookCheckRequest request = new CookCheckRequest(List.of(
                new CookCheckItemRequest("Пицца Маргарита", 2),
                new CookCheckItemRequest("Борщ", 1)));

        CookCheckResponse response = cookingCheckService.check(request);

        assertThat(response.canCook()).isTrue();
        assertThat(response.estimatedCookingTimeMinutes()).isEqualTo(20);
        assertThat(response.unavailableDishes()).isEmpty();
        assertThat(meterRegistry.get("kitchen.order.checks").tag("result", "can_cook")
                .counter().count()).isEqualTo(1.0);
    }

    @Test
    @DisplayName("check: блюда нет на кухне, заказ нельзя приготовить, время равно 0")
    void checkReturnsUnavailableDishWhenDishMissing() {
        when(dishRepository.findByName("Борщ"))
                .thenReturn(Optional.of(new Dish(2L, "Борщ", List.of("Свёкла"), 20)));
        when(dishRepository.findByName("Суши-сет")).thenReturn(Optional.empty());
        CookCheckRequest request = new CookCheckRequest(List.of(
                new CookCheckItemRequest("Борщ", 1),
                new CookCheckItemRequest("Суши-сет", 1)));

        CookCheckResponse response = cookingCheckService.check(request);

        assertThat(response.canCook()).isFalse();
        assertThat(response.estimatedCookingTimeMinutes()).isZero();
        assertThat(response.unavailableDishes())
                .extracting(UnavailableDishResponse::dishName)
                .containsExactly("Суши-сет");
        assertThat(meterRegistry.get("kitchen.order.checks").tag("result", "cannot_cook")
                .counter().count()).isEqualTo(1.0);
    }
}