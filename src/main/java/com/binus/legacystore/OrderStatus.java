package com.binus.legacystore;

public enum OrderStatus {
    PENDING,
    PAID,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    public static OrderStatus fromString(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Order status cannot be null or empty");
        }
        return OrderStatus.valueOf(status.trim().toUpperCase());
    }
}
