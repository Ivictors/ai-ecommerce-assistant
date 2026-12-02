package com.victor.ecommerce.infrastructure.research;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.victor.ecommerce.application.research.WebSearchStatus;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.io.IOException;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DuckDuckGoSearchAdapterTest {

    private final DuckDuckGoSearchAdapter adapter = new DuckDuckGoSearchAdapter(
            new ObjectMapper(),
            URI.create("https://api.duckduckgo.com/"),
            HttpClient.newHttpClient());

    @Test
    void parsesAbstractAndRelatedTopicsWithProvenance() {
        String body = """
                {
                  "Heading": "Java",
                  "AbstractText": "A programming language.",
                  "AbstractURL": "https://en.wikipedia.org/wiki/Java_(programming_language)",
                  "RelatedTopics": [
                    {"Text": "Java documentation", "FirstURL": "https://docs.oracle.com/en/java/"}
                  ]
                }
                """;

        var response = adapter.parse(body, 5, Instant.parse("2026-12-02T00:00:00Z"));

        assertEquals(WebSearchStatus.SUCCESS, response.status());
        assertEquals(2, response.results().size());
        assertEquals("DuckDuckGo", response.results().get(0).source());
        assertEquals("2026-12-02T00:00:00Z", response.results().get(0).retrievedAt().toString());
    }

    @Test
    void reportsNoResultsForEmptyProviderResponse() {
        var response = adapter.parse("{\"Heading\":\"\",\"RelatedTopics\":[]}", 5, Instant.now());

        assertEquals(WebSearchStatus.NO_RESULTS, response.status());
        assertTrue(response.results().isEmpty());
    }

    @Test
    void rejectsMalformedPrivateAndNonHttpsResultUrls() {
        assertFalse(DuckDuckGoSearchAdapter.isSafeResultUrl(URI.create("not-a-url")));
        assertFalse(DuckDuckGoSearchAdapter.isSafeResultUrl(URI.create("http://example.com/result")));
        assertFalse(DuckDuckGoSearchAdapter.isSafeResultUrl(URI.create("https://127.0.0.1/admin")));
        assertFalse(DuckDuckGoSearchAdapter.isSafeResultUrl(URI.create("https://user:password@example.com/result")));
    }

    @Test
    void rejectsUnapprovedProviderEndpoint() {
        assertFalse(DuckDuckGoSearchAdapter.isApprovedProviderEndpoint(URI.create("https://localhost/")));
        assertFalse(DuckDuckGoSearchAdapter.isApprovedProviderEndpoint(URI.create("http://api.duckduckgo.com/")));
        assertTrue(DuckDuckGoSearchAdapter.isApprovedProviderEndpoint(URI.create("https://api.duckduckgo.com/")));
    }

    @Test
    void reportsBlockedContentWhenOnlyUnsafeResultsAreReturned() {
        String body = """
                {"RelatedTopics":[{"Text":"private","FirstURL":"https://127.0.0.1/admin"}]}
                """;

        var response = adapter.parse(body, 5, Instant.now());

        assertEquals(WebSearchStatus.BLOCKED_CONTENT, response.status());
        assertTrue(response.results().isEmpty());
    }

    @Test
    void treatsRedirectResponseAsProviderFailureWithoutFollowingIt() {
        var redirectingAdapter = new DuckDuckGoSearchAdapter(
                new ObjectMapper(),
                URI.create("https://api.duckduckgo.com/"),
                request -> new DuckDuckGoHttpTransport.HttpResponseData(302, ""));

        var response = redirectingAdapter.search("java", 5);

        assertEquals(WebSearchStatus.PROVIDER_FAILURE, response.status());
    }

    @Test
    void treatsTimeoutOrTransportFailureAsProviderFailure() {
        var failingAdapter = new DuckDuckGoSearchAdapter(
                new ObjectMapper(),
                URI.create("https://api.duckduckgo.com/"),
                request -> { throw new IOException("timeout"); });

        var response = failingAdapter.search("java", 5);

        assertEquals(WebSearchStatus.PROVIDER_FAILURE, response.status());
        assertEquals("Search provider request failed", response.failureReason());
    }
}
