package com.example.inventory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.inventory.dto.ItemQuantityRequest;
import com.example.inventory.dto.ItemRequest;
import com.example.inventory.dto.ItemResponse;
import com.example.inventory.dto.ProductRequest;
import com.example.inventory.dto.WarehouseRequest;
import com.example.inventory.exception.ConflictException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.repository.inmemory.InMemoryItemRepository;
import com.example.inventory.repository.inmemory.InMemoryProductRepository;
import com.example.inventory.repository.inmemory.InMemoryWarehouseRepository;

class ItemServiceTest {

    private WarehouseService warehouses;
    private ProductService products;
    private ItemService items;
    private Long warehouseId;
    private Long productId;

    @BeforeEach
    void setUp() {
        var itemRepo = new InMemoryItemRepository();
        warehouses = new WarehouseService(new InMemoryWarehouseRepository(), itemRepo);
        products = new ProductService(new InMemoryProductRepository(), itemRepo,
                new AllowedItemCatalog(java.util.List.of("banana", "apple")));
        items = new ItemService(itemRepo, warehouses, products);
        warehouseId = warehouses.create(new WarehouseRequest("Main", "Oakland")).id();
        productId = products.create(new ProductRequest("banana", "W-1", new BigDecimal("9.99"))).id();
    }

    @Test
    void addThenGetAndListIncludeProductDetails() {
        ItemResponse added = items.add(warehouseId, new ItemRequest(productId, 5));

        assertThat(added.productName()).isEqualTo("banana");
        assertThat(added.sku()).isEqualTo("W-1");
        assertThat(added.quantity()).isEqualTo(5);
        assertThat(items.get(warehouseId, productId)).isEqualTo(added);
        assertThat(items.list(warehouseId)).containsExactly(added);
    }

    @Test
    void addSameProductTwiceIsConflict() {
        items.add(warehouseId, new ItemRequest(productId, 5));

        assertThatThrownBy(() -> items.add(warehouseId, new ItemRequest(productId, 1)))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void sameProductCanBeInTwoWarehouses() {
        Long other = warehouses.create(new WarehouseRequest("Annex", "Fremont")).id();

        items.add(warehouseId, new ItemRequest(productId, 5));
        items.add(other, new ItemRequest(productId, 7));

        assertThat(items.get(warehouseId, productId).quantity()).isEqualTo(5);
        assertThat(items.get(other, productId).quantity()).isEqualTo(7);
    }

    @Test
    void addWithMissingWarehouseOrProductIsNotFound() {
        assertThatThrownBy(() -> items.add(99L, new ItemRequest(productId, 1)))
                .isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> items.add(warehouseId, new ItemRequest(99L, 1)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void updateQuantityChangesOnlyQuantity() {
        items.add(warehouseId, new ItemRequest(productId, 5));

        ItemResponse updated = items.updateQuantity(warehouseId, productId, new ItemQuantityRequest(12));

        assertThat(updated.quantity()).isEqualTo(12);
        assertThat(items.list(warehouseId)).hasSize(1);
    }

    @Test
    void getUpdateRemoveMissingItemIsNotFound() {
        assertThatThrownBy(() -> items.get(warehouseId, productId)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> items.updateQuantity(warehouseId, productId, new ItemQuantityRequest(1)))
                .isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> items.remove(warehouseId, productId)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void removeDeletesItem() {
        items.add(warehouseId, new ItemRequest(productId, 5));

        items.remove(warehouseId, productId);

        assertThat(items.list(warehouseId)).isEmpty();
    }

    @Test
    void deletingStockedProductIsConflict() {
        items.add(warehouseId, new ItemRequest(productId, 5));

        assertThatThrownBy(() -> products.delete(productId)).isInstanceOf(ConflictException.class);
    }
}
