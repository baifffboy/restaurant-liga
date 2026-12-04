package ru.liga.kitchen.service;

import ru.liga.kitchen.dto.request.CookCheckRequest;
import ru.liga.kitchen.dto.response.CookCheckResponse;

/**
 * Сервис проверки возможности приготовления заказа.
 */
public interface CookingCheckService {

    /**
     * Проверяет, может ли кухня приготовить заказ.
     * Сейчас заказ считается выполнимым, если каждое блюдо есть в складских данных.
     * Время приготовления заказа — максимальное из времён его блюд (блюда готовятся параллельно).
     * После подключения БД сюда добавится проверка остатков ингредиентов.
     *
     * @param request позиции заказа
     * @return результат проверки
     */
    CookCheckResponse check(CookCheckRequest request);
}