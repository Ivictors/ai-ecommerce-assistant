package com.victor.ecommerce.application.idea;

public class IdeaWorkspaceNotFoundException extends IdeaNotFoundException {
    public IdeaWorkspaceNotFoundException() {
        super("Idea workspace not found");
    }
}
