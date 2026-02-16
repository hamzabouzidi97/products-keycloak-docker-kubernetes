package com.docker.core.dto.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ProductDto(@NotBlank(message = "Product label is required")  String label,
                         @NotNull(message = "Category ID is required")
                         Long categoryId) {
}
