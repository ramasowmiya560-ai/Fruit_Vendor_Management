package com.fruitvendor.dto;

import com.fruitvendor.entity.Order;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id, String customerName, String customerPhone, LocalDateTime orderDate,
        String status, BigDecimal totalAmount, List<OrderItemResponse> items
) {
    public static OrderResponse from(Order o) {
        return new OrderResponse(o.getId(), o.getCustomerName(), o.getCustomerPhone(), o.getOrderDate(),
                o.getStatus().name(), o.getTotalAmount(),
                o.getItems().stream().map(OrderItemResponse::from).toList());
    }
}
