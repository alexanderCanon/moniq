package com.moniq.api.paymentreview.domain;

public enum PaymentMethod {
    DEPOSIT_SLIP,
    CASH;

    public String toDatabaseValue() {
        return name().toLowerCase();
    }

    public static PaymentMethod fromDatabaseValue(String value) {
        return PaymentMethod.valueOf(value.toUpperCase());
    }
}
