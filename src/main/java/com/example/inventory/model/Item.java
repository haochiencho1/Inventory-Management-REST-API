package com.example.inventory.model;

/** A product held at a warehouse, with the quantity on hand. Unique per (warehouseId, productId). */
public record Item(Long id, Long warehouseId, Long productId, int quantity) {
}
