package com.fruitvendor.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record StockUpdateRequest(
        @NotNull(message = "Quantity is required") @DecimalMin(value = "0", message = "Quantity cannot be negative") BigDecimal quantityKg
) {}
