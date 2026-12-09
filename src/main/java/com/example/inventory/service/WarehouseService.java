package com.example.inventory.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.inventory.dto.WarehouseRequest;
import com.example.inventory.exception.ConflictException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.model.Warehouse;
import com.example.inventory.repository.ItemRepository;
import com.example.inventory.repository.WarehouseRepository;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouses;
    private final ItemRepository items;

    public WarehouseService(WarehouseRepository warehouses, ItemRepository items) {
        this.warehouses = warehouses;
        this.items = items;
    }

    public List<Warehouse> list() {
        return warehouses.findAll();
    }

    public Warehouse get(Long id) {
        return warehouses.findById(id)
                .orElseThrow(() -> new NotFoundException("Warehouse " + id + " not found"));
    }

    public Warehouse create(WarehouseRequest request) {
        return warehouses.save(new Warehouse(null, request.name(), request.location()));
    }

    public Warehouse update(Long id, WarehouseRequest request) {
        get(id);
        return warehouses.save(new Warehouse(id, request.name(), request.location()));
    }

    public void delete(Long id) {
        get(id);
        if (items.existsByWarehouseId(id)) {
            throw new ConflictException("Warehouse " + id + " still has items; remove them first");
        }
        warehouses.deleteById(id);
    }
}
