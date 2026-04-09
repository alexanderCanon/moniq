package com.moniq.api.workspace.adapters.out.persistence;

import com.moniq.api.workspace.application.port.out.WorkspaceReader;
import com.moniq.api.workspace.domain.Workspace;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class WorkspacePersistenceAdapter implements WorkspaceReader {

    private final WorkspaceJpaRepository workspaceJpaRepository;

    public WorkspacePersistenceAdapter(WorkspaceJpaRepository workspaceJpaRepository) {
        this.workspaceJpaRepository = workspaceJpaRepository;
    }

    @Override
    public Optional<Workspace> findById(UUID workspaceId) {
        return workspaceJpaRepository.findById(workspaceId).map(this::toDomain);
    }

    public WorkspaceJpaEntity save(WorkspaceJpaEntity entity) {
        return workspaceJpaRepository.save(entity);
    }

    public boolean isEmpty() {
        return workspaceJpaRepository.count() == 0;
    }

    private Workspace toDomain(WorkspaceJpaEntity entity) {
        return new Workspace(
                entity.getId(),
                entity.getName(),
                entity.getCategory(),
                entity.getTimezone(),
                entity.getCurrency(),
                entity.getLocale(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
