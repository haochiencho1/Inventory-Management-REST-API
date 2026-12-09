package com.example.inventory.dto;

public record ItemResponse(
        Long id,
        Long warehouseId,
        Long productId,
        String productName,
        String sku,
        int quantity) {
}
