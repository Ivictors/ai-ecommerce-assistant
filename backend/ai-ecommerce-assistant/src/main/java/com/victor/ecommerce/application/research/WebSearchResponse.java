package com.victor.ecommerce.application.research;

import java.util.List;

public record WebSearchResponse(
        WebSearchStatus status,
        List<WebSearchResult> results,
        String failureReason
) {
    public WebSearchResponse {
        results = List.copyOf(results == null ? List.of() : results);
    }

    public static WebSearchResponse of(WebSearchStatus status, List<WebSearchResult> results) {
        return new WebSearchResponse(status, results, null);
    }

    public static WebSearchResponse failure(WebSearchStatus status, String reason) {
        return new WebSearchResponse(status, List.of(), reason);
    }
}
