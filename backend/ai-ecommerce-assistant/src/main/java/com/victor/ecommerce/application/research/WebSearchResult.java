package com.victor.ecommerce.application.research;

import java.net.URI;
import java.time.Instant;

public record WebSearchResult(
        String title,
        URI url,
        String snippet,
        String source,
        Instant retrievedAt
) {
}
