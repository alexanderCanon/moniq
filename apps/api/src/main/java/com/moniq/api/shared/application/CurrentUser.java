package com.moniq.api.shared.application;

import com.moniq.api.identity.domain.UserRole;

import java.util.UUID;

public record CurrentUser(
        UUID userId,
        UUID workspaceId,
        String email,
        UserRole role
) {
}
