package com.victor.ecommerce.presentation.rest.chat;

import com.victor.ecommerce.infrastructure.ai.dto.IdeaRefinementResponse;

import java.util.List;

public record IdeaRefinementData(String summary, List<Suggestion> suggestions, List<String> unresolvedQuestions) {
    public record Suggestion(String kind, String content) {
    }

    public static IdeaRefinementData from(IdeaRefinementResponse response) {
        List<Suggestion> suggestions = response.artifacts() == null ? List.of() : response.artifacts().stream()
                .map(item -> new Suggestion(item.kind(), item.content())).toList();
        return new IdeaRefinementData(response.summary(), suggestions,
                response.unresolvedQuestions() == null ? List.of() : response.unresolvedQuestions());
    }
}
