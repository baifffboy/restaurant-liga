package ru.liga.kitchen.service;

import ru.liga.kitchen.dto.request.DishCreateRequest;
import ru.liga.kitchen.dto.request.DishUpdateRequest;
import ru.liga.kitchen.dto.response.DishResponse;
import ru.liga.kitchen.exception.DishAlreadyExistsException;
import ru.liga.kitchen.exception.DishNotFoundException;

/**
 * Сервис работы со складскими данными блюд.
 */
public interface DishService {

    /**
     * Возвращает складские данные блюда.
     *
     * @param id идентификатор блюда
     * @return данные блюда
     * @throws DishNotFoundException если блюдо не найдено
     */
    DishResponse getDish(Long id);

    /**
     * Добавляет новое блюдо.
     *
     * @param request данные нового блюда
     * @return созданное блюдо
     * @throws DishAlreadyExistsException если блюдо с таким названием уже есть
     */
    DishResponse createDish(DishCreateRequest request);

    /**
     * Изменяет ингредиенты и время приготовления блюда.
     *
     * @param id      идентификатор блюда
     * @param request новые данные
     * @return обновлённое блюдо
     * @throws DishNotFoundException если блюдо не найдено
     */
    DishResponse updateDish(Long id, DishUpdateRequest request);

    /**
     * Удаляет информацию о блюде.
     *
     * @param id идентификатор блюда
     * @throws DishNotFoundException если блюдо не найдено
     */
    void deleteDish(Long id);
}