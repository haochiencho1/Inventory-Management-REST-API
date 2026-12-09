package com.example.inventory.repository;

import java.util.List;
import java.util.Optional;

import com.example.inventory.model.Warehouse;

public interface WarehouseRepository {

    List<Warehouse> findAll();

    Optional<Warehouse> findById(Long id);

    Warehouse save(Warehouse warehouse);

    void deleteById(Long id);
}
