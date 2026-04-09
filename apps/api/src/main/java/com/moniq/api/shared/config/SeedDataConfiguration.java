package com.moniq.api.shared.config;

import com.moniq.api.identity.adapters.out.persistence.UserJpaEntity;
import com.moniq.api.identity.adapters.out.persistence.UserPersistenceAdapter;
import com.moniq.api.identity.domain.UserRole;
import com.moniq.api.workspace.adapters.out.persistence.WorkspaceJpaEntity;
import com.moniq.api.workspace.adapters.out.persistence.WorkspacePersistenceAdapter;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.UUID;

@Configuration
public class SeedDataConfiguration {

    @Bean
    public ApplicationRunner seedRunner(
            SeedProperties seedProperties,
            WorkspacePersistenceAdapter workspacePersistenceAdapter,
            UserPersistenceAdapter userPersistenceAdapter,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (!seedProperties.enabled() || !workspacePersistenceAdapter.isEmpty()) {
                return;
            }

            WorkspaceJpaEntity workspace = new WorkspaceJpaEntity();
            workspace.setId(UUID.fromString("11111111-1111-1111-1111-111111111111"));
            workspace.setName("MoniQ Demo Workspace");
            workspace.setCategory("variedades");
            workspace.setTimezone("America/Guatemala");
            workspace.setCurrency("GTQ");
            workspace.setLocale("es-GT");
            workspace.setCreatedAt(Instant.now());
            workspace.setUpdatedAt(Instant.now());
            workspacePersistenceAdapter.save(workspace);

            createUser(
                    userPersistenceAdapter,
                    passwordEncoder,
                    workspace.getId(),
                    UUID.fromString("22222222-2222-2222-2222-222222222222"),
                    "Demo Owner",
                    seedProperties.ownerEmail(),
                    seedProperties.ownerPassword(),
                    UserRole.OWNER
            );

            createUser(
                    userPersistenceAdapter,
                    passwordEncoder,
                    workspace.getId(),
                    UUID.fromString("33333333-3333-3333-3333-333333333333"),
                    "Demo Admin",
                    seedProperties.adminEmail(),
                    seedProperties.adminPassword(),
                    UserRole.ADMIN
            );
        };
    }

    private void createUser(
            UserPersistenceAdapter userPersistenceAdapter,
            PasswordEncoder passwordEncoder,
            UUID workspaceId,
            UUID userId,
            String fullName,
            String email,
            String rawPassword,
            UserRole role
    ) {
        UserJpaEntity user = new UserJpaEntity();
        user.setId(userId);
        user.setWorkspaceId(workspaceId);
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role.toDatabaseValue());
        user.setActive(true);
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());
        userPersistenceAdapter.save(user);
    }
}
