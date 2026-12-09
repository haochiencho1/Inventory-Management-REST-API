package com.example.inventory.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.inventory.dto.ProductRequest;
import com.example.inventory.exception.ConflictException;
import com.example.inventory.exception.InvalidItemException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.model.Product;
import com.example.inventory.repository.ItemRepository;
import com.example.inventory.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository products;
    private final ItemRepository items;
    private final AllowedItemCatalog catalog;

    public ProductService(ProductRepository products, ItemRepository items, AllowedItemCatalog catalog) {
        this.products = products;
        this.items = items;
        this.catalog = catalog;
    }

    public List<Product> list() {
        return products.findAll();
    }

    public Product get(Long id) {
        return products.findById(id)
                .orElseThrow(() -> new NotFoundException("Product " + id + " not found"));
    }

    public Product create(ProductRequest request) {
        requireAllowedName(request.name());
        requireSkuAvailable(request.sku(), null);
        return products.save(new Product(null, request.name(), request.sku(), request.price()));
    }

    public Product update(Long id, ProductRequest request) {
        get(id);
        requireAllowedName(request.name());
        requireSkuAvailable(request.sku(), id);
        return products.save(new Product(id, request.name(), request.sku(), request.price()));
    }

    public void delete(Long id) {
        get(id);
        if (items.existsByProductId(id)) {
            throw new ConflictException("Product " + id + " is still stocked in a warehouse; remove those items first");
        }
        products.deleteById(id);
    }

    private void requireAllowedName(String name) {
        if (!catalog.isAllowed(name)) {
            throw new InvalidItemException("'" + name + "' is not an allowed item; allowed: "
                    + String.join(", ", catalog.list()));
        }
    }

    private void requireSkuAvailable(String sku, Long ownId) {
        products.findBySku(sku)
                .filter(existing -> !existing.id().equals(ownId))
                .ifPresent(existing -> {
                    throw new ConflictException("SKU '" + sku + "' is already used by product " + existing.id());
                });
    }
}
