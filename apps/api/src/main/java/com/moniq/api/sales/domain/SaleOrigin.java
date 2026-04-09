package com.moniq.api.sales.domain;

public enum SaleOrigin {
    ADMIN,
    WHATSAPP,
    EXTERNAL;

    public String toDatabaseValue() {
        return name().toLowerCase();
    }

    public static SaleOrigin fromDatabaseValue(String value) {
        return SaleOrigin.valueOf(value.toUpperCase());
    }
}
