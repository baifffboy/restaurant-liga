package ru.liga.waiter.repository;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import ru.liga.waiter.model.MenuItem;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory реализация {@link MenuItemRepositoryInterface}. Активна в профиле {@code in-memory}.
 */
@Repository
@Profile("in-memory")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MenuItemRepository implements MenuItemRepositoryInterface {

    Map<Long, MenuItem> storage = new ConcurrentHashMap<>();
    AtomicLong idSequence = new AtomicLong();

    @Override
    public <S extends MenuItem> S save(S item) {
        if (item.getId() == null) {
            item.setId(idSequence.incrementAndGet());
        }
        storage.put(item.getId(), item);
        return item;
    }

    @Override
    public Optional<MenuItem> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Optional<MenuItem> findByNameIgnoreCase(String name) {
        return storage.values().stream()
                .filter(item -> item.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    @Override
    public Page<MenuItem> findAll(Pageable pageable) {
        List<MenuItem> sorted = storage.values().stream()
                .sorted(Comparator.comparing(MenuItem::getId))
                .toList();
        int from = (int) Math.min(pageable.getOffset(), sorted.size());
        int to = Math.min(from + pageable.getPageSize(), sorted.size());
        return new PageImpl<>(sorted.subList(from, to), pageable, sorted.size());
    }

    @Override
    public boolean existsById(Long id) {
        return storage.containsKey(id);
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }
}