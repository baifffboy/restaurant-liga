package ru.liga.kitchen.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import ru.liga.kitchen.config.TestcontainersConfig;
import ru.liga.kitchen.model.Dish;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Интеграционные тесты MyBatis-маппера блюд на реальном PostgreSQL (Testcontainers), профиль {@code db}.
 * Контейнер берётся из {@link TestcontainersConfig}.
 * Проверяют работу {@code StringListTypeHandler} и регистронезависимый поиск.
 */
@SpringBootTest
@ActiveProfiles("db")
@TestPropertySource(properties = {"spring.liquibase.contexts=test", "spring.kafka.listener.auto-startup=false"})
@Import(TestcontainersConfig.class)
class DishRepositoryDbIntegrationTest {

    @Autowired
    DishRepositoryDb dishRepositoryDb;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE dish RESTART IDENTITY CASCADE");
    }

    @Test
    @DisplayName("insert сохраняет блюдо и генерирует id; findById возвращает его с ингредиентами")
    void insertAndFindById() {
        Dish dish = new Dish(null, "Тестовое блюдо", List.of("Соль", "Перец"), 10);

        dishRepositoryDb.insert(dish);

        assertThat(dish.getId()).isNotNull();
        Optional<Dish> found = dishRepositoryDb.findById(dish.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Тестовое блюдо");
        assertThat(found.get().getIngredients()).containsExactly("Соль", "Перец");
        assertThat(found.get().getCookingTimeMinutes()).isEqualTo(10);
    }

    @Test
    @DisplayName("findByName игнорирует регистр")
    void findByNameIgnoresCase() {
        dishRepositoryDb.insert(new Dish(null, "Паста Карбонара", List.of("Спагетти"), 12));

        Optional<Dish> found = dishRepositoryDb.findByName("паста карбонара");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Паста Карбонара");
    }

    @Test
    @DisplayName("existsByName возвращает false для отсутствующего блюда")
    void existsByNameReturnsFalse() {
        assertThat(dishRepositoryDb.existsByName("Несуществующее")).isFalse();
    }

    @Test
    @DisplayName("update изменяет ингредиенты и время приготовления")
    void updateChangesIngredientsAndTime() {
        Dish dish = new Dish(null, "Салат", List.of("Помидор"), 5);
        dishRepositoryDb.insert(dish);

        dish.setIngredients(List.of("Помидор", "Огурец"));
        dish.setCookingTimeMinutes(7);
        dishRepositoryDb.update(dish);

        Dish updated = dishRepositoryDb.findById(dish.getId()).orElseThrow();
        assertThat(updated.getIngredients()).containsExactly("Помидор", "Огурец");
        assertThat(updated.getCookingTimeMinutes()).isEqualTo(7);
    }
}