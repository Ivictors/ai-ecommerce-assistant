package com.victor.ecommerce.infrastructure.research;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.victor.ecommerce.application.research.WebSearchPort;
import com.victor.ecommerce.application.research.WebSearchResponse;
import com.victor.ecommerce.application.research.WebSearchResult;
import com.victor.ecommerce.application.research.WebSearchStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.IOException;
import java.net.InetAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class DuckDuckGoSearchAdapter implements WebSearchPort {

    private static final String PROVIDER_HOST = "api.duckduckgo.com";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(5);
    private static final int MAX_RESPONSE_BYTES = 1_000_000;

    private final ObjectMapper objectMapper;
    private final URI endpoint;
    private final DuckDuckGoHttpTransport transport;

    @Inject
    public DuckDuckGoSearchAdapter(
            ObjectMapper objectMapper,
            @ConfigProperty(name = "assistant.web-search.duckduckgo.endpoint", defaultValue = "https://api.duckduckgo.com/") String endpoint) {
        this(objectMapper, URI.create(endpoint), HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(REQUEST_TIMEOUT)
                .build());
    }

    public DuckDuckGoSearchAdapter(ObjectMapper objectMapper, URI endpoint, HttpClient httpClient) {
        this(objectMapper, endpoint, request -> {
            var response = httpClient.send(request, java.net.http.HttpResponse.BodyHandlers.ofByteArray());
            if (response.body().length > MAX_RESPONSE_BYTES) {
                return new DuckDuckGoHttpTransport.HttpResponseData(413, "");
            }
            return new DuckDuckGoHttpTransport.HttpResponseData(
                    response.statusCode(),
                    new String(response.body(), StandardCharsets.UTF_8));
        });
    }

    DuckDuckGoSearchAdapter(ObjectMapper objectMapper, URI endpoint, DuckDuckGoHttpTransport transport) {
        this.objectMapper = objectMapper;
        this.endpoint = endpoint;
        this.transport = transport;
    }

    @Override
    public WebSearchResponse search(String query, int maxResults) {
        if (!isApprovedProviderEndpoint(endpoint)) {
            return WebSearchResponse.failure(WebSearchStatus.PROVIDER_FAILURE, "Search provider is not configured safely");
        }

        URI requestUri = URI.create(endpoint + "?q=" + URLEncoder.encode(query, StandardCharsets.UTF_8)
                + "&format=json&no_html=1&skip_disambig=1");
        HttpRequest request = HttpRequest.newBuilder(requestUri)
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/json")
                .header("User-Agent", "ai-ecommerce-assistant-web-search/1.0")
                .GET()
                .build();

        try {
            DuckDuckGoHttpTransport.HttpResponseData response = transport.send(request);
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return WebSearchResponse.failure(WebSearchStatus.PROVIDER_FAILURE, "Search provider unavailable");
            }
            return parse(response.body(), maxResults, Instant.now());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return WebSearchResponse.failure(WebSearchStatus.PROVIDER_FAILURE, "Search provider request interrupted");
        } catch (IOException | RuntimeException exception) {
            return WebSearchResponse.failure(WebSearchStatus.PROVIDER_FAILURE, "Search provider request failed");
        }
    }

    WebSearchResponse parse(String body, int maxResults, Instant retrievedAt) {
        try {
            JsonNode root = objectMapper.readTree(body);
            List<WebSearchResult> results = new ArrayList<>();
            int blocked = 0;
            blocked += addResult(root, results, maxResults, retrievedAt);
            blocked += addRelatedTopics(root.path("RelatedTopics"), results, maxResults, retrievedAt);

            if (results.isEmpty()) {
                return WebSearchResponse.of(blocked > 0 ? WebSearchStatus.BLOCKED_CONTENT : WebSearchStatus.NO_RESULTS, results);
            }
            return WebSearchResponse.of(blocked > 0 ? WebSearchStatus.PARTIAL_RESULTS : WebSearchStatus.SUCCESS, results);
        } catch (IOException | RuntimeException exception) {
            return WebSearchResponse.failure(WebSearchStatus.PROVIDER_FAILURE, "Search provider returned invalid data");
        }
    }

    private int addRelatedTopics(JsonNode topics, List<WebSearchResult> results, int maxResults, Instant retrievedAt) {
        int blocked = 0;
        if (!topics.isArray()) {
            return 0;
        }
        for (JsonNode topic : topics) {
            if (results.size() >= maxResults) {
                break;
            }
            if (topic.has("Topics")) {
                blocked += addRelatedTopics(topic.path("Topics"), results, maxResults, retrievedAt);
            } else {
                blocked += addResult(topic, results, maxResults, retrievedAt);
            }
        }
        return blocked;
    }

    private int addResult(JsonNode node, List<WebSearchResult> results, int maxResults, Instant retrievedAt) {
        if (results.size() >= maxResults) {
            return 0;
        }
        String urlValue = text(node, "AbstractURL", "FirstURL");
        String snippet = text(node, "AbstractText", "Text");
        if (urlValue == null || snippet == null) {
            return 0;
        }
        URI url;
        try {
            url = URI.create(urlValue);
        } catch (IllegalArgumentException exception) {
            return 1;
        }
        if (!isSafeResultUrl(url)) {
            return 1;
        }
        String title = text(node, "Heading");
        if (title == null) {
            title = snippet.length() > 80 ? snippet.substring(0, 80) : snippet;
        }
        results.add(new WebSearchResult(title, url, snippet, "DuckDuckGo", retrievedAt));
        return 0;
    }

    private String text(JsonNode node, String... fields) {
        for (String field : fields) {
            JsonNode value = node.get(field);
            if (value != null && value.isTextual() && !value.asText().isBlank()) {
                return value.asText();
            }
        }
        return null;
    }

    static boolean isApprovedProviderEndpoint(URI uri) {
        return uri != null
                && "https".equalsIgnoreCase(uri.getScheme())
                && PROVIDER_HOST.equalsIgnoreCase(uri.getHost())
                && uri.getUserInfo() == null;
    }

    static boolean isSafeResultUrl(URI uri) {
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme())
                || uri.getHost() == null || uri.getUserInfo() != null) {
            return false;
        }
        try {
            for (InetAddress address : InetAddress.getAllByName(uri.getHost())) {
                if (address.isAnyLocalAddress() || address.isLoopbackAddress()
                        || address.isLinkLocalAddress() || address.isSiteLocalAddress()
                        || address.isMulticastAddress()) {
                    return false;
                }
            }
            return true;
        } catch (IOException exception) {
            return false;
        }
    }
}
