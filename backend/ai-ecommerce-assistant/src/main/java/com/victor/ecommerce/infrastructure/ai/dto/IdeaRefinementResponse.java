package com.victor.ecommerce.infrastructure.ai.dto;

import java.util.List;

public record IdeaRefinementResponse(String summary, List<Artifact> artifacts, List<String> unresolvedQuestions) {
    public record Artifact(String kind, String content) {
    }
}
