package ru.liga.waiter.service.impl;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import ru.liga.waiter.dto.request.MenuItemRequest;
import ru.liga.waiter.dto.response.MenuItemResponse;
import ru.liga.waiter.dto.response.PageResponse;
import ru.liga.waiter.exception.MenuItemAlreadyExistsException;
import ru.liga.waiter.exception.MenuItemNotFoundException;
import ru.liga.waiter.mapper.MenuItemMapper;
import ru.liga.waiter.model.MenuItem;
import ru.liga.waiter.repository.MenuItemRepositoryInterface;
import ru.liga.waiter.service.MenuService;

import java.util.List;

/**
 * Бизнес-логика работы с меню.
 * Хранилище (БД или память) выбирается профилем Spring: {@code db} или {@code in-memory}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MenuServiceImpl implements MenuService {

    MenuItemRepositoryInterface menuItemRepository;
    MenuItemMapper menuItemMapper;

    @Override
    public PageResponse<MenuItemResponse> getMenu(int page, int size) {
        log.debug("Получение меню: page={}, size={}", page, size);
        Page<MenuItem> pageResult = menuItemRepository.findAll(PageRequest.of(page, size));
        List<MenuItemResponse> items = menuItemMapper.toResponseList(pageResult.getContent());
        return PageResponse.of(items, page, size, pageResult.getTotalElements());
    }

    @Override
    public MenuItemResponse createMenuItem(MenuItemRequest request) {
        log.info("Создание позиции меню «{}»", request.name());
        if (menuItemRepository.findByNameIgnoreCase(request.name()).isPresent()) {
            throw new MenuItemAlreadyExistsException(request.name());
        }
        MenuItem saved = menuItemRepository.save(menuItemMapper.toModel(request));
        log.info("Позиция меню создана: id={}", saved.getId());
        return menuItemMapper.toResponse(saved);
    }

    @Override
    public MenuItemResponse updateMenuItem(Long id, MenuItemRequest request) {
        log.info("Изменение позиции меню id={}", id);
        MenuItem item = menuItemRepository.findById(id).orElseThrow(() -> new MenuItemNotFoundException(id));
        menuItemRepository.findByNameIgnoreCase(request.name())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new MenuItemAlreadyExistsException(request.name());
                });
        menuItemMapper.updateModel(request, item);
        return menuItemMapper.toResponse(menuItemRepository.save(item));
    }

    @Override
    public void deleteMenuItem(Long id) {
        log.info("Удаление позиции меню id={}", id);
        if (!menuItemRepository.existsById(id)) {
            throw new MenuItemNotFoundException(id);
        }
        menuItemRepository.deleteById(id);
    }
}