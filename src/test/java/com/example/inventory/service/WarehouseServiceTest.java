package com.example.inventory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.inventory.dto.ItemRequest;
import com.example.inventory.dto.ProductRequest;
import com.example.inventory.dto.WarehouseRequest;
import com.example.inventory.exception.ConflictException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.model.Warehouse;
import com.example.inventory.repository.inmemory.InMemoryItemRepository;
import com.example.inventory.repository.inmemory.InMemoryProductRepository;
import com.example.inventory.repository.inmemory.InMemoryWarehouseRepository;

import java.math.BigDecimal;

class WarehouseServiceTest {

    private WarehouseService warehouses;
    private ProductService products;
    private ItemService items;

    @BeforeEach
    void setUp() {
        var itemRepo = new InMemoryItemRepository();
        warehouses = new WarehouseService(new InMemoryWarehouseRepository(), itemRepo);
        products = new ProductService(new InMemoryProductRepository(), itemRepo,
                new AllowedItemCatalog(java.util.List.of("banana", "apple")));
        items = new ItemService(itemRepo, warehouses, products);
    }

    @Test
    void createAssignsIdAndGetReturnsIt() {
        Warehouse created = warehouses.create(new WarehouseRequest("Main", "Oakland"));

        assertThat(created.id()).isNotNull();
        assertThat(warehouses.get(created.id())).isEqualTo(created);
        assertThat(warehouses.list()).containsExactly(created);
    }

    @Test
    void updateReplacesFields() {
        Warehouse created = warehouses.create(new WarehouseRequest("Main", "Oakland"));

        Warehouse updated = warehouses.update(created.id(), new WarehouseRequest("Main HQ", "San Jose"));

        assertThat(updated).isEqualTo(new Warehouse(created.id(), "Main HQ", "San Jose"));
    }

    @Test
    void getMissingThrowsNotFound() {
        assertThatThrownBy(() -> warehouses.get(99L)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> warehouses.update(99L, new WarehouseRequest("x", "y")))
                .isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> warehouses.delete(99L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteRemovesWarehouse() {
        Warehouse created = warehouses.create(new WarehouseRequest("Main", "Oakland"));

        warehouses.delete(created.id());

        assertThat(warehouses.list()).isEmpty();
    }

    @Test
    void deleteWithItemsIsConflict() {
        Warehouse w = warehouses.create(new WarehouseRequest("Main", "Oakland"));
        var p = products.create(new ProductRequest("banana", "W-1", new BigDecimal("9.99")));
        items.add(w.id(), new ItemRequest(p.id(), 5));

        assertThatThrownBy(() -> warehouses.delete(w.id())).isInstanceOf(ConflictException.class);

        items.remove(w.id(), p.id());
        warehouses.delete(w.id());
        assertThat(warehouses.list()).isEmpty();
    }
}
