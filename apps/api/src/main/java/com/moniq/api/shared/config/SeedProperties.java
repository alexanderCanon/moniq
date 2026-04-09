package com.moniq.api.shared.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "moniq.seed")
public record SeedProperties(
        boolean enabled,
        String ownerEmail,
        String ownerPassword,
        String adminEmail,
        String adminPassword
) {
}
