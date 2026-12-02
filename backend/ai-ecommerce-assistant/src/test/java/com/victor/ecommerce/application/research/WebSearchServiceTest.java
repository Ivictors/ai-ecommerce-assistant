package com.victor.ecommerce.application.research;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebSearchServiceTest {

    @Test
    void rejectsBlankAndOversizedQueriesBeforeCallingProvider() {
        RecordingPort port = new RecordingPort();
        WebSearchService service = new WebSearchService(port, () -> true);

        assertEquals(WebSearchStatus.INVALID_QUERY, service.search(" ").status());
        assertEquals(WebSearchStatus.INVALID_QUERY, service.search("x".repeat(201)).status());
        assertEquals(0, port.calls);
    }

    @Test
    void boundsResultsAndTrimsQuery() {
        RecordingPort port = new RecordingPort();
        WebSearchService service = new WebSearchService(port, () -> true);

        service.search("  java  ");

        assertEquals("java", port.query);
        assertEquals(WebSearchService.MAX_RESULTS, port.maxResults);
    }

    @Test
    void returnsRateLimitedWithoutCallingProvider() {
        RecordingPort port = new RecordingPort();
        WebSearchService service = new WebSearchService(port, () -> false);

        WebSearchResponse response = service.search("java");

        assertEquals(WebSearchStatus.RATE_LIMITED, response.status());
        assertEquals(0, port.calls);
        assertTrue(response.results().isEmpty());
    }

    private static final class RecordingPort implements WebSearchPort {
        private int calls;
        private String query;
        private int maxResults;

        @Override
        public WebSearchResponse search(String query, int maxResults) {
            calls++;
            this.query = query;
            this.maxResults = maxResults;
            return WebSearchResponse.of(WebSearchStatus.NO_RESULTS, List.of());
        }
    }
}
