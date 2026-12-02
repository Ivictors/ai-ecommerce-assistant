package com.victor.ecommerce.infrastructure.persistence.idea;

import com.victor.ecommerce.application.idea.IdeaArtifactRepository;
import com.victor.ecommerce.domain.idea.IdeaArtifact;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PanacheIdeaArtifactRepository implements IdeaArtifactRepository, PanacheRepository<IdeaArtifact> {
    @Override public void persist(IdeaArtifact artifact) { PanacheRepository.super.persist(artifact); }
    @Override public Optional<IdeaArtifact> findByIdAndWorkspaceId(Long artifactId, Long workspaceId) {
        return find("id = ?1 and workspace.id = ?2", artifactId, workspaceId).firstResultOptional();
    }
    @Override public List<IdeaArtifact> findByWorkspaceId(Long workspaceId) {
        return find("workspace.id = ?1 order by updatedAt desc", workspaceId).list();
    }
    @Override public void delete(IdeaArtifact artifact) { PanacheRepository.super.delete(artifact); }
}
