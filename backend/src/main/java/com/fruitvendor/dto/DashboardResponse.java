package com.fruitvendor.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        long totalFruits,
        BigDecimal totalStockKg,
        long totalOrders,
        BigDecimal salesTotal,            // total of CONFIRMED orders only
        List<FruitResponse> lowStockFruits
) {}
