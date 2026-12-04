package com.fruitvendor.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record OrderRequest(
        @NotBlank(message = "Customer name is required") String customerName,
        String customerPhone,
        @NotEmpty(message = "Add at least one fruit to the order") @Valid List<OrderItemRequest> items
) {}
