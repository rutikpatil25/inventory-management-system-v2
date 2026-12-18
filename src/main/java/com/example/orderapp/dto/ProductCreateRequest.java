package com.example.orderapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductCreateRequest(
        @NotBlank(message = "Product name is required") @Size(max = 150) String name,
        @Size(max = 1000) String description,
        @NotNull(message = "Price is required") @DecimalMin(value = "0.01", message = "Price must be greater than 0") BigDecimal price,
        @NotNull(message = "Category id is required") Long categoryId,
        @NotNull(message = "Initial quantity is required") @Min(value = 0, message = "Quantity cannot be negative") Integer quantity
) {}
