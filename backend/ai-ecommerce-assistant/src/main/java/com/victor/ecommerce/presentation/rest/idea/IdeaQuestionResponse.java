package com.victor.ecommerce.presentation.rest.idea;

import com.victor.ecommerce.application.idea.IdeaQuestionView;

public record IdeaQuestionResponse(Long id, String question, String answer, boolean resolved) {
    public static IdeaQuestionResponse from(IdeaQuestionView view) {
        return new IdeaQuestionResponse(view.id(), view.question(), view.answer(), view.resolved());
    }
}
