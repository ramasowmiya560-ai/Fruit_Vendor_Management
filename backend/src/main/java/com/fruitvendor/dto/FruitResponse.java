package com.fruitvendor.dto;

import com.fruitvendor.entity.Fruit;
import java.math.BigDecimal;

public record FruitResponse(
        Long id, String name, String category, BigDecimal pricePerKg, BigDecimal quantityKg,
        String description, String imageUrl, boolean lowStock
) {
    // lowStock is true when the stock is at or below the threshold
    public static FruitResponse from(Fruit f, BigDecimal lowStockThreshold) {
        return new FruitResponse(f.getId(), f.getName(), f.getCategory().name(), f.getPricePerKg(),
                f.getQuantityKg(), f.getDescription(), f.getImageUrl(),
                f.getQuantityKg().compareTo(lowStockThreshold) <= 0);
    }
}
