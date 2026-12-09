package com.example.inventory.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record ItemQuantityRequest(
        @NotNull @PositiveOrZero Integer quantity) {
}
