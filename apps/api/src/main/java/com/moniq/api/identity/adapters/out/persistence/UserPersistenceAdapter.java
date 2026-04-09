package com.moniq.api.identity.adapters.out.persistence;

import com.moniq.api.identity.application.port.out.UserReader;
import com.moniq.api.identity.domain.User;
import com.moniq.api.identity.domain.UserRole;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserPersistenceAdapter implements UserReader {

    private final UserJpaRepository userJpaRepository;

    public UserPersistenceAdapter(UserJpaRepository userJpaRepository) {
        this.userJpaRepository = userJpaRepository;
    }

    @Override
    public Optional<User> findActiveByEmail(String email) {
        return userJpaRepository.findByEmailAndActiveTrue(email)
                .map(this::toDomain);
    }

    public UserJpaEntity save(UserJpaEntity entity) {
        return userJpaRepository.save(entity);
    }

    private User toDomain(UserJpaEntity entity) {
        return new User(
                entity.getId(),
                entity.getWorkspaceId(),
                entity.getFullName(),
                entity.getEmail(),
                entity.getPasswordHash(),
                UserRole.fromDatabaseValue(entity.getRole()),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
