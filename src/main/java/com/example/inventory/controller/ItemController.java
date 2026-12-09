package com.example.inventory.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.inventory.dto.ItemQuantityRequest;
import com.example.inventory.dto.ItemRequest;
import com.example.inventory.dto.ItemResponse;
import com.example.inventory.service.ItemService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/warehouses/{warehouseId}/items")
public class ItemController {

    private final ItemService service;

    public ItemController(ItemService service) {
        this.service = service;
    }

    @GetMapping
    public List<ItemResponse> list(@PathVariable Long warehouseId) {
        return service.list(warehouseId);
    }

    @GetMapping("/{productId}")
    public ItemResponse get(@PathVariable Long warehouseId, @PathVariable Long productId) {
        return service.get(warehouseId, productId);
    }

    @PostMapping
    public ResponseEntity<ItemResponse> add(@PathVariable Long warehouseId, @Valid @RequestBody ItemRequest request) {
        ItemResponse created = service.add(warehouseId, request);
        URI location = URI.create("/api/warehouses/" + warehouseId + "/items/" + created.productId());
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{productId}")
    public ItemResponse updateQuantity(@PathVariable Long warehouseId, @PathVariable Long productId,
            @Valid @RequestBody ItemQuantityRequest request) {
        return service.updateQuantity(warehouseId, productId, request);
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> remove(@PathVariable Long warehouseId, @PathVariable Long productId) {
        service.remove(warehouseId, productId);
        return ResponseEntity.noContent().build();
    }
}
