package ru.liga.kitchen.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.liga.kitchen.dto.request.DishCreateRequest;
import ru.liga.kitchen.dto.request.DishUpdateRequest;
import ru.liga.kitchen.dto.response.DishResponse;
import ru.liga.kitchen.exception.DishAlreadyExistsException;
import ru.liga.kitchen.exception.DishNotFoundException;
import ru.liga.kitchen.mapper.DishMapper;
import ru.liga.kitchen.model.Dish;
import ru.liga.kitchen.repository.DishRepositoryInterface;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit-тесты {@link DishServiceImpl}: зависимости заменены моками.
 */
@ExtendWith(MockitoExtension.class)
class DishServiceImplTest {

    private static final Long ID = 1L;

    @Mock
    DishRepositoryInterface dishRepository;

    @Mock
    DishMapper dishMapper;

    @InjectMocks
    DishServiceImpl dishService;

    private final Dish dish = new Dish(ID, "Борщ", List.of("Свёкла", "Капуста"), 20);
    private final DishResponse response = new DishResponse(ID, "Борщ", List.of("Свёкла", "Капуста"), 20);

    @Test
    @DisplayName("getDish: возвращает блюдо, если оно найдено")
    void getDishReturnsDish() {
        when(dishRepository.findById(ID)).thenReturn(Optional.of(dish));
        when(dishMapper.toResponse(dish)).thenReturn(response);

        assertThat(dishService.getDish(ID)).isEqualTo(response);
    }

    @Test
    @DisplayName("getDish: бросает DishNotFoundException, если блюдо не найдено")
    void getDishThrowsWhenNotFound() {
        when(dishRepository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dishService.getDish(ID))
                .isInstanceOf(DishNotFoundException.class)
                .hasMessage("Блюдо с id=1 не найдено");
        verifyNoInteractions(dishMapper);
    }

    @Test
    @DisplayName("createDish: сохраняет новое блюдо и возвращает ответ")
    void createDishSavesNewDish() {
        DishCreateRequest request = new DishCreateRequest("Борщ", List.of("Свёкла", "Капуста"), 20);
        Dish newDish = new Dish(null, "Борщ", List.of("Свёкла", "Капуста"), 20);
        when(dishRepository.existsByName("Борщ")).thenReturn(false);
        when(dishMapper.toModel(request)).thenReturn(newDish);
        when(dishRepository.insert(newDish)).thenReturn(1);
        when(dishMapper.toResponse(newDish)).thenReturn(response);

        assertThat(dishService.createDish(request)).isEqualTo(response);
        verify(dishRepository).insert(newDish);
    }

    @Test
    @DisplayName("createDish: бросает DishAlreadyExistsException, если название занято")
    void createDishThrowsWhenNameExists() {
        DishCreateRequest request = new DishCreateRequest("Борщ", List.of("Свёкла"), 20);
        when(dishRepository.existsByName("Борщ")).thenReturn(true);

        assertThatThrownBy(() -> dishService.createDish(request))
                .isInstanceOf(DishAlreadyExistsException.class)
                .hasMessageContaining("Борщ");
        verify(dishRepository, never()).insert(any(Dish.class));
    }

    @Test
    @DisplayName("updateDish: обновляет ингредиенты и время приготовления")
    void updateDishUpdatesDish() {
        DishUpdateRequest request = new DishUpdateRequest(List.of("Свёкла", "Говядина"), 25);
        when(dishRepository.findById(ID)).thenReturn(Optional.of(dish));
        when(dishRepository.update(dish)).thenReturn(1);
        when(dishMapper.toResponse(dish)).thenReturn(response);

        assertThat(dishService.updateDish(ID, request)).isEqualTo(response);
        verify(dishMapper).updateModel(request, dish);
        verify(dishRepository).update(dish);
    }

    @Test
    @DisplayName("updateDish: бросает DishNotFoundException, если блюдо не найдено")
    void updateDishThrowsWhenNotFound() {
        DishUpdateRequest request = new DishUpdateRequest(List.of("Соль"), 5);
        when(dishRepository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dishService.updateDish(ID, request))
                .isInstanceOf(DishNotFoundException.class);
        verifyNoInteractions(dishMapper);
        verify(dishRepository, never()).update(any(Dish.class));
    }

    @Test
    @DisplayName("deleteDish: удаляет существующее блюдо")
    void deleteDishDeletesDish() {
        when(dishRepository.deleteById(ID)).thenReturn(1);

        assertThatCode(() -> dishService.deleteDish(ID)).doesNotThrowAnyException();
        verify(dishRepository).deleteById(ID);
    }

    @Test
    @DisplayName("deleteDish: бросает DishNotFoundException, если блюдо не найдено")
    void deleteDishThrowsWhenNotFound() {
        when(dishRepository.deleteById(ID)).thenReturn(0);

        assertThatThrownBy(() -> dishService.deleteDish(ID))
                .isInstanceOf(DishNotFoundException.class)
                .hasMessage("Блюдо с id=1 не найдено");
    }
}