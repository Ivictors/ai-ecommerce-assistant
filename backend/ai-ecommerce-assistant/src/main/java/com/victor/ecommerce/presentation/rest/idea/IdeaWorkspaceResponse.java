package com.victor.ecommerce.presentation.rest.idea;

import com.victor.ecommerce.application.idea.IdeaWorkspaceView;

import java.util.List;

public record IdeaWorkspaceResponse(Long id, String title, List<IdeaArtifactResponse> artifacts,
                                    List<IdeaQuestionResponse> unresolvedQuestions) {
    public static IdeaWorkspaceResponse from(IdeaWorkspaceView view) {
        return new IdeaWorkspaceResponse(view.id(), view.title(),
                view.artifacts().stream().map(IdeaArtifactResponse::from).toList(),
                view.unresolvedQuestions().stream().map(IdeaQuestionResponse::from).toList());
    }
}
