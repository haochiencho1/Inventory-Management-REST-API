package com.example.inventory.repository.inmemory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.example.inventory.model.Warehouse;
import com.example.inventory.repository.WarehouseRepository;

/** Mock data layer; replace with a JPA-backed implementation once PostgreSQL is connected. */
@Repository
public class InMemoryWarehouseRepository implements WarehouseRepository {

    private final Map<Long, Warehouse> store = new ConcurrentSkipListMap<>();
    private final AtomicLong ids = new AtomicLong();

    @Override
    public List<Warehouse> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public Optional<Warehouse> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Warehouse save(Warehouse warehouse) {
        Long id = warehouse.id() != null ? warehouse.id() : ids.incrementAndGet();
        Warehouse saved = new Warehouse(id, warehouse.name(), warehouse.location());
        store.put(id, saved);
        return saved;
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
