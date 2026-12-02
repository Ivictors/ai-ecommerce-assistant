package com.victor.ecommerce.presentation.rest.idea;

import com.victor.ecommerce.application.idea.IdeaArtifactView;

public record IdeaArtifactResponse(Long id, String kind, String source, String state, String content) {
    public static IdeaArtifactResponse from(IdeaArtifactView view) {
        return new IdeaArtifactResponse(view.id(), view.kind(), view.source(), view.state(), view.content());
    }
}
