package ru.liga.kitchen.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.liga.kitchen.dto.request.DishCreateRequest;
import ru.liga.kitchen.dto.request.DishUpdateRequest;
import ru.liga.kitchen.dto.response.DishResponse;
import ru.liga.kitchen.exception.DishAlreadyExistsException;
import ru.liga.kitchen.exception.DishNotFoundException;
import ru.liga.kitchen.mapper.DishMapper;
import ru.liga.kitchen.model.Dish;
import ru.liga.kitchen.repository.DishRepository;
import ru.liga.kitchen.service.DishService;

/**
 * Бизнес-логика работы со складскими данными блюд.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DishServiceImpl implements DishService {

    DishRepository dishRepository;
    DishMapper dishMapper;

    @Override
    public DishResponse getDish(Long id) {
        log.debug("Получение блюда id={}", id);
        return dishMapper.toResponse(findOrThrow(id));
    }

    @Override
    public DishResponse createDish(DishCreateRequest request) {
        log.info("Создание блюда «{}»", request.name());
        if (dishRepository.existsByName(request.name())) {
            throw new DishAlreadyExistsException(request.name());
        }
        Dish saved = dishRepository.save(dishMapper.toModel(request));
        log.info("Блюдо создано: id={}, название=«{}»", saved.getId(), saved.getName());
        return dishMapper.toResponse(saved);
    }

    @Override
    public DishResponse updateDish(Long id, DishUpdateRequest request) {
        log.info("Изменение блюда id={}", id);
        Dish dish = findOrThrow(id);
        dishMapper.updateModel(request, dish);
        return dishMapper.toResponse(dishRepository.save(dish));
    }

    @Override
    public void deleteDish(Long id) {
        log.info("Удаление блюда id={}", id);
        if (!dishRepository.deleteById(id)) {
            throw new DishNotFoundException(id);
        }
    }

    private Dish findOrThrow(Long id) {
        return dishRepository.findById(id).orElseThrow(() -> new DishNotFoundException(id));
    }
}
