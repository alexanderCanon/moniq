package com.moniq.api.sales.domain;

public enum SaleStatus {
    PENDING,
    PAID,
    SHIPPED,
    CANCELLED,
    REFUNDED;

    public String toDatabaseValue() {
        return name().toLowerCase();
    }

    public static SaleStatus fromDatabaseValue(String value) {
        return SaleStatus.valueOf(value.toUpperCase());
    }
}
