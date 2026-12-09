package com.example.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ItemRequest(
        @NotNull Long productId,
        @NotNull @PositiveOrZero Integer quantity) {
}
