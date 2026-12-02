package com.victor.ecommerce.application.research;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class WebSearchService {

    public static final int MAX_RESULTS = 5;
    private static final int MAX_QUERY_LENGTH = 200;

    private final WebSearchPort searchPort;
    private final SearchRateLimiter rateLimiter;

    public WebSearchService(WebSearchPort searchPort, SearchRateLimiter rateLimiter) {
        this.searchPort = searchPort;
        this.rateLimiter = rateLimiter;
    }

    public WebSearchResponse search(String query) {
        if (query == null || query.isBlank() || query.trim().length() > MAX_QUERY_LENGTH) {
            return WebSearchResponse.failure(WebSearchStatus.INVALID_QUERY, "Search query is invalid");
        }
        if (!rateLimiter.tryAcquire()) {
            return WebSearchResponse.failure(WebSearchStatus.RATE_LIMITED, "Search rate limit exceeded");
        }
        return searchPort.search(query.trim(), MAX_RESULTS);
    }
}
