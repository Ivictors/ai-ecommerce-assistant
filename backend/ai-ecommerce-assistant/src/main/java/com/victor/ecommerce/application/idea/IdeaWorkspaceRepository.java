package com.victor.ecommerce.application.idea;

import com.victor.ecommerce.domain.idea.IdeaWorkspace;

import java.util.List;
import java.util.Optional;

public interface IdeaWorkspaceRepository {
    void persist(IdeaWorkspace workspace);
    Optional<IdeaWorkspace> findByIdAndUserId(Long workspaceId, Long userId);
    List<IdeaWorkspace> findByUserId(Long userId);
}
