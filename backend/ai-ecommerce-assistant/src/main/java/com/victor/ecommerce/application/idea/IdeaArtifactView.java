package com.victor.ecommerce.application.idea;

import com.victor.ecommerce.domain.idea.IdeaArtifact;

public record IdeaArtifactView(Long id, String kind, String source, String state, String content) {
    public static IdeaArtifactView from(IdeaArtifact artifact) {
        return new IdeaArtifactView(artifact.getId(), artifact.getKind().name(), artifact.getSource().name(),
                artifact.getState().name(), artifact.getContent());
    }
}
