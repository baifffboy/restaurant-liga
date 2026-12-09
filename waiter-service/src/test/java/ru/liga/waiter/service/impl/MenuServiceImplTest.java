package ru.liga.waiter.service.impl;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import ru.liga.waiter.dto.request.MenuItemRequest;
import ru.liga.waiter.dto.response.MenuItemResponse;
import ru.liga.waiter.dto.response.PageResponse;
import ru.liga.waiter.exception.MenuItemAlreadyExistsException;
import ru.liga.waiter.exception.MenuItemNotFoundException;
import ru.liga.waiter.mapper.MenuItemMapper;
import ru.liga.waiter.model.MenuItem;
import ru.liga.waiter.repository.MenuItemRepositoryInterface;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit-тесты {@link MenuServiceImpl}: зависимости заменены моками.
 */
@ExtendWith(MockitoExtension.class)
class MenuServiceImplTest {

    private static final Long ID = 1L;

    @Mock
    MenuItemRepositoryInterface menuItemRepository;

    @Mock
    MenuItemMapper menuItemMapper;

    @InjectMocks
    MenuServiceImpl menuService;

    private final MenuItem item = new MenuItem(ID, "Борщ", "Со сметаной", new BigDecimal("320.00"));
    private final MenuItemResponse response = new MenuItemResponse(ID, "Борщ", "Со сметаной", new BigDecimal("320.00"));
    private final MenuItemRequest request = new MenuItemRequest("Борщ", "Со сметаной", new BigDecimal("320.00"));

    @Test
    @DisplayName("getMenu: возвращает страницу с данными для пагинации")
    void getMenuReturnsPage() {
        List<MenuItem> items = List.of(item, new MenuItem(2L, "Тирамису", "Десерт", new BigDecimal("380.00")));
        List<MenuItemResponse> responses = List.of(response,
                new MenuItemResponse(2L, "Тирамису", "Десерт", new BigDecimal("380.00")));
        PageRequest pageable = PageRequest.of(0, 2);
        when(menuItemRepository.findAll(pageable)).thenReturn(new PageImpl<>(items, pageable, 5));
        when(menuItemMapper.toResponseList(items)).thenReturn(responses);

        PageResponse<MenuItemResponse> page = menuService.getMenu(0, 2);

        assertThat(page.content()).isEqualTo(responses);
        assertThat(page.page()).isZero();
        assertThat(page.size()).isEqualTo(2);
        assertThat(page.totalElements()).isEqualTo(5);
        assertThat(page.totalPages()).isEqualTo(3);
    }

    @Test
    @DisplayName("createMenuItem: сохраняет новую позицию")
    void createMenuItemSavesItem() {
        MenuItem newItem = new MenuItem(null, "Борщ", "Со сметаной", new BigDecimal("320.00"));
        when(menuItemRepository.findByNameIgnoreCase("Борщ")).thenReturn(Optional.empty());
        when(menuItemMapper.toModel(request)).thenReturn(newItem);
        when(menuItemRepository.save(newItem)).thenReturn(item);
        when(menuItemMapper.toResponse(item)).thenReturn(response);

        assertThat(menuService.createMenuItem(request)).isEqualTo(response);
        verify(menuItemRepository).save(newItem);
    }

    @Test
    @DisplayName("createMenuItem: бросает MenuItemAlreadyExistsException, если название занято")
    void createMenuItemThrowsWhenNameExists() {
        when(menuItemRepository.findByNameIgnoreCase("Борщ")).thenReturn(Optional.of(item));

        assertThatThrownBy(() -> menuService.createMenuItem(request))
                .isInstanceOf(MenuItemAlreadyExistsException.class)
                .hasMessageContaining("Борщ");
        verify(menuItemRepository, never()).save(any(MenuItem.class));
    }

    @Test
    @DisplayName("updateMenuItem: обновляет позицию")
    void updateMenuItemUpdatesItem() {
        when(menuItemRepository.findById(ID)).thenReturn(Optional.of(item));
        when(menuItemRepository.findByNameIgnoreCase("Борщ")).thenReturn(Optional.empty());
        when(menuItemRepository.save(item)).thenReturn(item);
        when(menuItemMapper.toResponse(item)).thenReturn(response);

        assertThat(menuService.updateMenuItem(ID, request)).isEqualTo(response);
        verify(menuItemMapper).updateModel(request, item);
    }

    @Test
    @DisplayName("updateMenuItem: можно сохранить прежнее название этой же позиции")
    void updateMenuItemAllowsOwnName() {
        when(menuItemRepository.findById(ID)).thenReturn(Optional.of(item));
        when(menuItemRepository.findByNameIgnoreCase("Борщ")).thenReturn(Optional.of(item));
        when(menuItemRepository.save(item)).thenReturn(item);
        when(menuItemMapper.toResponse(item)).thenReturn(response);

        assertThat(menuService.updateMenuItem(ID, request)).isEqualTo(response);
    }

    @Test
    @DisplayName("updateMenuItem: бросает MenuItemNotFoundException, если позиции нет")
    void updateMenuItemThrowsWhenNotFound() {
        when(menuItemRepository.findById(ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> menuService.updateMenuItem(ID, request))
                .isInstanceOf(MenuItemNotFoundException.class)
                .hasMessage("Позиция меню с id=1 не найдена");
        verify(menuItemRepository, never()).save(any(MenuItem.class));
    }

    @Test
    @DisplayName("updateMenuItem: бросает MenuItemAlreadyExistsException, если название занято другой позицией")
    void updateMenuItemThrowsWhenNameTakenByAnotherItem() {
        MenuItem another = new MenuItem(2L, "Борщ", "Другая", new BigDecimal("100.00"));
        when(menuItemRepository.findById(ID)).thenReturn(Optional.of(item));
        when(menuItemRepository.findByNameIgnoreCase("Борщ")).thenReturn(Optional.of(another));

        assertThatThrownBy(() -> menuService.updateMenuItem(ID, request))
                .isInstanceOf(MenuItemAlreadyExistsException.class);
        verify(menuItemRepository, never()).save(any(MenuItem.class));
    }

    @Test
    @DisplayName("deleteMenuItem: удаляет существующую позицию")
    void deleteMenuItemDeletesItem() {
        when(menuItemRepository.existsById(ID)).thenReturn(true);

        assertThatCode(() -> menuService.deleteMenuItem(ID)).doesNotThrowAnyException();
        verify(menuItemRepository).deleteById(ID);
    }

    @Test
    @DisplayName("deleteMenuItem: бросает MenuItemNotFoundException, если позиции нет")
    void deleteMenuItemThrowsWhenNotFound() {
        when(menuItemRepository.existsById(ID)).thenReturn(false);

        assertThatThrownBy(() -> menuService.deleteMenuItem(ID))
                .isInstanceOf(MenuItemNotFoundException.class);
        verify(menuItemRepository, never()).deleteById(ID);
    }
}