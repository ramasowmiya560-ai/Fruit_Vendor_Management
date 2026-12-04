package com.fruitvendor.dto;

import com.fruitvendor.entity.Category;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record FruitRequest(
        @NotBlank(message = "Fruit name is required") String name,
        @NotNull(message = "Category is required") Category category,
        @NotNull(message = "Price per kg is required") @DecimalMin(value = "0.01", message = "Price must be greater than 0") BigDecimal pricePerKg,
        @NotNull(message = "Quantity is required") @DecimalMin(value = "0", message = "Quantity cannot be negative") BigDecimal quantityKg,
        String description,
        String imageUrl
) {}
