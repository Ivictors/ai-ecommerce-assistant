package com.victor.ecommerce.application.idea;

import com.victor.ecommerce.domain.idea.IdeaWorkspace;

import java.util.List;

public record IdeaWorkspaceView(Long id, String title, List<IdeaArtifactView> artifacts,
                                List<IdeaQuestionView> unresolvedQuestions) {
    public static IdeaWorkspaceView from(IdeaWorkspace workspace, List<IdeaArtifactView> artifacts,
                                         List<IdeaQuestionView> questions) {
        return new IdeaWorkspaceView(workspace.getId(), workspace.getTitle(), artifacts, questions);
    }
}
