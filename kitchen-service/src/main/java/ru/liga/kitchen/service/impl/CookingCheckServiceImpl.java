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
import ru.liga.kitchen.repository.DishRepository;
import ru.liga.kitchen.service.CookingCheckService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Реализация {@link CookingCheckService}: бизнес-логика проверки возможности приготовления заказа.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CookingCheckServiceImpl implements CookingCheckService {

    DishRepository dishRepository;
    CookingCheckMetrics cookingCheckMetrics;

    @Override
    public CookCheckResponse check(CookCheckRequest request) {
        log.info("Проверка возможности приготовления заказа из {} поз.", request.items().size());
        List<UnavailableDishResponse> unavailable = new ArrayList<>();
        int maxCookingTime = 0;

        for (CookCheckItemRequest item : request.items()) {
            Optional<Dish> dish = dishRepository.findByName(item.dishName());
            if (dish.isPresent()) {
                maxCookingTime = Math.max(maxCookingTime, dish.get().getCookingTimeMinutes());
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
}