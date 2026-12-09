package com.example.inventory.repository;

import java.util.List;
import java.util.Optional;

import com.example.inventory.model.Item;

public interface ItemRepository {

    List<Item> findByWarehouseId(Long warehouseId);

    Optional<Item> findByWarehouseIdAndProductId(Long warehouseId, Long productId);

    boolean existsByWarehouseId(Long warehouseId);

    boolean existsByProductId(Long productId);

    Item save(Item item);

    void deleteById(Long id);
}
