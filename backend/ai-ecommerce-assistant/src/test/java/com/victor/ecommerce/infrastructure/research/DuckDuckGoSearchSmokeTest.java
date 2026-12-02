package com.victor.ecommerce.infrastructure.research;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;

import static org.junit.jupiter.api.Assertions.assertFalse;

@Tag("integration")
class DuckDuckGoSearchSmokeTest {

    @Test
    void reachesDuckDuckGoWhenExplicitlyEnabled() {
        Assumptions.assumeTrue(Boolean.getBoolean("duckduckgo.smoke"),
                "Set -Dduckduckgo.smoke=true to run the live provider smoke test");

        var adapter = new DuckDuckGoSearchAdapter(
                new ObjectMapper(),
                URI.create("https://api.duckduckgo.com/"),
                HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build());

        var response = adapter.search("Quarkus", 3);

        assertFalse(response.status().name().equals("PROVIDER_FAILURE"), response.failureReason());
    }
}
