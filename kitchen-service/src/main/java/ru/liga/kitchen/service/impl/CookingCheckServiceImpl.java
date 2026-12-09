package ru.liga.kitchen.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.liga.kitchen.dto.request.CookCheckItemRequest;
import ru.liga.kitchen.dto.request.CookCheckRequest;
import ru.liga.kitchen.dto.response.CookCheckResponse;
import ru.liga.kitchen.dto.response.UnavailableDishResponse;
import ru.liga.kitchen.metrics.CookingCheckMetrics;
import ru.liga.kitchen.model.Dish;
import ru.liga.kitchen.repository.DishRepositoryInterface;
import ru.liga.kitchen.service.CookingCheckService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Реализация {@link CookingCheckService}: бизнес-логика проверки возможности приготовления заказа.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CookingCheckServiceImpl implements CookingCheckService {

    DishRepositoryInterface dishRepository;
    CookingCheckMetrics cookingCheckMetrics;

    @Override
    public CookCheckResponse check(CookCheckRequest request) {
        log.info("Проверка возможности приготовления заказа из {} поз.", request.items().size());
        Map<String, Dish> dishesByName = loadDishes(request.items());
        List<UnavailableDishResponse> unavailable = new ArrayList<>();
        int maxCookingTime = 0;

        for (CookCheckItemRequest item : request.items()) {
            Dish dish = dishesByName.get(normalize(item.dishName()));
            if (dish != null) {
                maxCookingTime = Math.max(maxCookingTime, dish.getCookingTimeMinutes());
            } else {
                log.warn("Блюдо «{}» отсутствует в складских данных", item.dishName());
                unavailable.add(new UnavailableDishResponse(item.dishName(),
                        "Блюдо отсутствует в складских данных кухни"));
            }
        }

        boolean canCook = unavailable.isEmpty();
        log.info("Результат проверки заказа: canCook={}, время={} мин", canCook, maxCookingTime);
        cookingCheckMetrics.checkCompleted(canCook);
        return new CookCheckResponse(canCook, canCook ? maxCookingTime : 0, unavailable);
    }

    /**
     * Загружает все блюда заказа одним запросом и индексирует их по названию без учёта регистра.
     */
    private Map<String, Dish> loadDishes(List<CookCheckItemRequest> items) {
        List<String> names = items.stream()
                .map(CookCheckItemRequest::dishName)
                .distinct()
                .toList();
        if (names.isEmpty()) {
            return Map.of();
        }
        return dishRepository.findByNames(names).stream()
                .collect(Collectors.toMap(dish -> normalize(dish.getName()), Function.identity(),
                        (first, second) -> first));
    }

    private String normalize(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}