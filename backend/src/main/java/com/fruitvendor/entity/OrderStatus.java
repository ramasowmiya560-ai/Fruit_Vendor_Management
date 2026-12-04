package com.fruitvendor.entity;

// PENDING   = order saved, stock NOT reduced yet
// CONFIRMED = stock has been reduced
// CANCELLED = order cancelled (stock is restored if it was confirmed)
public enum OrderStatus {
    PENDING, CONFIRMED, CANCELLED
}
