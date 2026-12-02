package com.victor.ecommerce.infrastructure.persistence.idea;

import com.victor.ecommerce.application.idea.IdeaWorkspaceRepository;
import com.victor.ecommerce.domain.idea.IdeaWorkspace;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PanacheIdeaWorkspaceRepository implements IdeaWorkspaceRepository, PanacheRepository<IdeaWorkspace> {
    @Override public void persist(IdeaWorkspace workspace) { PanacheRepository.super.persist(workspace); }
    @Override public Optional<IdeaWorkspace> findByIdAndUserId(Long workspaceId, Long userId) {
        return find("id = ?1 and user.id = ?2", workspaceId, userId).firstResultOptional();
    }
    @Override public List<IdeaWorkspace> findByUserId(Long userId) {
        return find("user.id = ?1 order by updatedAt desc", userId).list();
    }
}
