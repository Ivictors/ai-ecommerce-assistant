package com.victor.ecommerce.application.idea;

public abstract class IdeaNotFoundException extends RuntimeException {
    protected IdeaNotFoundException(String message) {
        super(message);
    }
}
