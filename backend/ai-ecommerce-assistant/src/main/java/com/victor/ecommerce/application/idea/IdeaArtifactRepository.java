package com.victor.ecommerce.application.idea;

import com.victor.ecommerce.domain.idea.IdeaArtifact;

import java.util.List;
import java.util.Optional;

public interface IdeaArtifactRepository {
    void persist(IdeaArtifact artifact);
    Optional<IdeaArtifact> findByIdAndWorkspaceId(Long artifactId, Long workspaceId);
    List<IdeaArtifact> findByWorkspaceId(Long workspaceId);
    void delete(IdeaArtifact artifact);
}
