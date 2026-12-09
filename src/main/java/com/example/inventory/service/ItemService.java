package com.example.inventory.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.inventory.dto.ItemQuantityRequest;
import com.example.inventory.dto.ItemRequest;
import com.example.inventory.dto.ItemResponse;
import com.example.inventory.exception.ConflictException;
import com.example.inventory.exception.NotFoundException;
import com.example.inventory.model.Item;
import com.example.inventory.model.Product;
import com.example.inventory.repository.ItemRepository;

@Service
public class ItemService {

    private final ItemRepository items;
    private final WarehouseService warehouseService;
    private final ProductService productService;

    public ItemService(ItemRepository items, WarehouseService warehouseService, ProductService productService) {
        this.items = items;
        this.warehouseService = warehouseService;
        this.productService = productService;
    }

public List<ItemResponse> list(Long warehouseId) {
        warehouseService.get(warehouseId);
        return items.findByWarehouseId(warehouseId).stream().map(this::toResponse).toList();
    }

    public ItemResponse get(Long warehouseId, Long productId) {
        warehouseService.get(warehouseId);
        return toResponse(find(warehouseId, productId));
    }

    public ItemResponse add(Long warehouseId, ItemRequest request) {
        warehouseService.get(warehouseId);
        productService.get(request.productId());
        if (items.findByWarehouseIdAndProductId(warehouseId, request.productId()).isPresent()) {
            throw new ConflictException("Product " + request.productId()
                    + " is already in warehouse " + warehouseId + "; update its quantity instead");
        }
        return toResponse(items.save(new Item(null, warehouseId, request.productId(), request.quantity())));
    }

    public ItemResponse updateQuantity(Long warehouseId, Long productId, ItemQuantityRequest request) {
        warehouseService.get(warehouseId);
        Item existing = find(warehouseId, productId);
        return toResponse(items.save(new Item(existing.id(), warehouseId, productId, request.quantity())));
    }

    public void remove(Long warehouseId, Long productId) {
        warehouseService.get(warehouseId);
        items.deleteById(find(warehouseId, productId).id());
    }

    private Item find(Long warehouseId, Long productId) {
        return items.findByWarehouseIdAndProductId(warehouseId, productId)
                .orElseThrow(() -> new NotFoundException(
                        "Product " + productId + " is not in warehouse " + warehouseId));
    }

    private ItemResponse toResponse(Item item) {
        Product product = productService.get(item.productId());
        return new ItemResponse(item.id(), item.warehouseId(), item.productId(),
                product.name(), product.sku(), item.quantity());
    }
}
