package com.example.inventory.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.inventory.dto.ProductRequest;
import com.example.inventory.exception.ConflictException;
import com.example.inventory.exception.InvalidItemException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.model.Product;
import com.example.inventory.repository.inmemory.InMemoryItemRepository;
import com.example.inventory.repository.inmemory.InMemoryProductRepository;

class ProductServiceTest {

    private ProductService products;

    @BeforeEach
    void setUp() {
        products = new ProductService(new InMemoryProductRepository(), new InMemoryItemRepository(),
                new AllowedItemCatalog(java.util.List.of("banana", "apple", "pineapple", "orange", "pear",
                        "tomato", "cucumber", "kiwi")));
    }

    private ProductRequest request(String sku) {
        return new ProductRequest("banana", sku, new BigDecimal("9.99"));
    }

    @Test
    void createWithUnlistedNameIsRejected() {
        assertThatThrownBy(() -> products.create(new ProductRequest("widget", "W-1", new BigDecimal("1"))))
                .isInstanceOf(InvalidItemException.class)
                .hasMessageContaining("widget")
                .hasMessageContaining("banana");
        assertThat(products.list()).isEmpty();
    }

    @Test
    void nameMatchIgnoresCaseAndSurroundingSpaces() {
        Product created = products.create(new ProductRequest("  KiWi ", "K-1", new BigDecimal("2")));

        assertThat(created.id()).isNotNull();
    }

    @Test
    void updateToUnlistedNameIsRejected() {
        Product created = products.create(request("W-1"));

        assertThatThrownBy(() -> products.update(created.id(),
                new ProductRequest("widget", "W-1", new BigDecimal("1"))))
                .isInstanceOf(InvalidItemException.class);
        assertThat(products.get(created.id()).name()).isEqualTo("banana");
    }

    @Test
    void createAndGet() {
        Product created = products.create(request("W-1"));

        assertThat(created.id()).isNotNull();
        assertThat(products.get(created.id())).isEqualTo(created);
        assertThat(products.list()).containsExactly(created);
    }

    @Test
    void duplicateSkuIsConflict() {
        products.create(request("W-1"));

        assertThatThrownBy(() -> products.create(request("W-1"))).isInstanceOf(ConflictException.class);
    }

    @Test
    void updateKeepingOwnSkuIsAllowed() {
        Product created = products.create(request("W-1"));

        Product updated = products.update(created.id(), new ProductRequest("apple", "W-1", new BigDecimal("12.50")));

        assertThat(updated.name()).isEqualTo("apple");
        assertThat(updated.price()).isEqualByComparingTo("12.50");
    }

    @Test
    void updateToAnotherProductsSkuIsConflict() {
        products.create(request("W-1"));
        Product second = products.create(request("W-2"));

        assertThatThrownBy(() -> products.update(second.id(), request("W-1")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void missingProductThrowsNotFound() {
        assertThatThrownBy(() -> products.get(99L)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> products.delete(99L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void deleteRemovesProduct() {
        Product created = products.create(request("W-1"));

        products.delete(created.id());

        assertThat(products.list()).isEmpty();
    }
}
