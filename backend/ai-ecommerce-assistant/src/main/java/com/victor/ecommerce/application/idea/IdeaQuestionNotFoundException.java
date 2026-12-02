package com.victor.ecommerce.application.idea;

public class IdeaQuestionNotFoundException extends IdeaNotFoundException {
    public IdeaQuestionNotFoundException() {
        super("Idea question not found");
    }
}
