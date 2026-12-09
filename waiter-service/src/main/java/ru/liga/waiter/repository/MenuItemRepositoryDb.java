package ru.liga.waiter.repository;

import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.liga.waiter.model.MenuItem;

import java.util.Optional;

/**
 * Spring Data репозиторий позиций меню. Активен в профиле {@code db}.
 */
@Profile("db")
public interface MenuItemRepositoryDb extends JpaRepository<MenuItem, Long>, MenuItemRepositoryInterface {

    @Override
    Optional<MenuItem> findByNameIgnoreCase(String name);
}