package com.victor.ecommerce.application.idea;

import com.victor.ecommerce.domain.idea.IdeaQuestion;

import java.util.List;
import java.util.Optional;

public interface IdeaQuestionRepository {
    void persist(IdeaQuestion question);
    Optional<IdeaQuestion> findByIdAndWorkspaceId(Long questionId, Long workspaceId);
    List<IdeaQuestion> findByWorkspaceId(Long workspaceId);
}
