package ru.liga.kitchen.repository;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.context.annotation.Profile;

/**
 * MyBatis-маппер для работы с таблицей {@code dish}.
 * SQL-запросы находятся в {@code resources/mapper/DishRepository.xml}.
 */
@Mapper
@Profile("db")
public interface DishRepositoryDb extends DishRepositoryInterface {

}