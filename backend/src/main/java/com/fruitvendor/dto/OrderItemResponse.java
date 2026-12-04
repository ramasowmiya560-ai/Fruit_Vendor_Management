package com.fruitvendor.dto;

import com.fruitvendor.entity.OrderItem;
import java.math.BigDecimal;

public record OrderItemResponse(Long fruitId, String fruitName, BigDecimal quantityKg, BigDecimal pricePerKg, BigDecimal subtotal) {
    public static OrderItemResponse from(OrderItem i) {
        return new OrderItemResponse(i.getFruit().getId(), i.getFruit().getName(),
                i.getQuantityKg(), i.getPricePerKg(), i.getSubtotal());
    }
}
