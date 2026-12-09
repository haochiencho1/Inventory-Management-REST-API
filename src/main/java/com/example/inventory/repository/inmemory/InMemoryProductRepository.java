package com.example.inventory.repository.inmemory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.example.inventory.model.Product;
import com.example.inventory.repository.ProductRepository;

/** Mock data layer; replace with a JPA-backed implementation once PostgreSQL is connected. */
@Repository
public class InMemoryProductRepository implements ProductRepository {

    private final Map<Long, Product> store = new ConcurrentSkipListMap<>();
    private final AtomicLong ids = new AtomicLong();

    @Override
    public List<Product> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return store.values().stream().filter(p -> p.sku().equals(sku)).findFirst();
    }

    @Override
    public Product save(Product product) {
        Long id = product.id() != null ? product.id() : ids.incrementAndGet();
        Product saved = new Product(id, product.name(), product.sku(), product.price());
        store.put(id, saved);
        return saved;
    }

    @Override
    public void deleteById(Long id) {
        store.remove(id);
    }
}
