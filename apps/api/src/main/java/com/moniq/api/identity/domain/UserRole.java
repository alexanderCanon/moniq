package com.moniq.api.identity.domain;

public enum UserRole {
    OWNER,
    ADMIN;

    public String asAuthority() {
        return "ROLE_" + name();
    }

    public static UserRole fromDatabaseValue(String value) {
        return UserRole.valueOf(value.toUpperCase());
    }

    public String toDatabaseValue() {
        return name().toLowerCase();
    }
}
