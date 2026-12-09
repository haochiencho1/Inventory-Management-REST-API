package com.example.inventory.repository.inmemory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.example.inventory.model.Item;
import com.example.inventory.repository.ItemRepository;

/** Mock data layer; replace with a JPA-backed implementation once PostgreSQL is connected. */
@Repository
public class InMemoryItemRepository implements ItemRepository {

    private final Map<Long, Item> store = new ConcurrentSkipListMap<>();
    private final AtomicLong ids = new AtomicLong();

    @Override
    public List<Item> findByWarehouseId(Long warehouseId) {
        return store.values().stream().filter(i -> i.warehouseId().equals(warehouseId)).toList();
    }

    @Override
    public Optional<Item> findByWarehouseIdAndProductId(Long warehouseId, Long productId) {
        return store.values().stream()
                .filter(i -> i.warehouseId().equals(warehouseId) && i.productId().equals(productId))
                .findFirst();
    }

    @Override
    public boolean existsByWarehouseId(Long warehouseId) {
        return store.values().stream().anyMatch(i -> i.warehouseId().equals(warehouseId));
    }

    @Override
    public boolean existsByProductId(Long productId) {
        return store.values().stream().anyMatch(i -> i.productId().equals(productId));
    }

    @Override
    public Item save(Item item) {
        Long id = item.id() != null ? item.id() : ids.incrementAndGet();
        Item saved = new Item(id, item.warehouseId(), item.productId(), item.quantity());
        store.put(id, saved);
        return saved;
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
