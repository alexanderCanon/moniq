package com.moniq.api.inventory.domain;

public enum InventoryMovementType {
    MANUAL_ADJUSTMENT,
    SALE_APPROVED,
    RESTOCK,
    CORRECTION;

    public String toDatabaseValue() {
        return name().toLowerCase();
    }

    public static InventoryMovementType fromDatabaseValue(String value) {
        return InventoryMovementType.valueOf(value.toUpperCase());
    }
}
