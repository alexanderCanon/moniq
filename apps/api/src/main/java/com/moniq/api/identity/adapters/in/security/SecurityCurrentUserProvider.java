package com.moniq.api.identity.adapters.in.security;

import com.moniq.api.identity.domain.UserRole;
import com.moniq.api.shared.application.CurrentUser;
import com.moniq.api.shared.application.CurrentUserProvider;
import com.moniq.api.shared.application.Exceptions;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class SecurityCurrentUserProvider implements CurrentUserProvider {

    @Override
    public CurrentUser getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
            throw Exceptions.unauthorized("Authentication is required");
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof AuthenticatedUser authenticatedUser)) {
            throw Exceptions.unauthorized("Authentication is required");
        }

        return new CurrentUser(
                authenticatedUser.userId(),
                authenticatedUser.workspaceId(),
                authenticatedUser.email(),
                UserRole.valueOf(authenticatedUser.role())
        );
    }
}
