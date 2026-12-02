package com.victor.ecommerce.application.idea;

import com.victor.ecommerce.domain.idea.IdeaQuestion;

public record IdeaQuestionView(Long id, String question, String answer, boolean resolved) {
    public static IdeaQuestionView from(IdeaQuestion question) {
        return new IdeaQuestionView(question.getId(), question.getQuestion(), question.getAnswer(), question.isResolved());
    }
}
