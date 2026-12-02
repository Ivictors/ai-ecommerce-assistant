package com.victor.ecommerce.infrastructure.research;

import com.victor.ecommerce.application.research.WebSearchResponse;
import com.victor.ecommerce.application.research.WebSearchService;
import dev.langchain4j.agent.tool.Tool;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class WebSearchTool {

    private final WebSearchService searchService;

    public WebSearchTool(WebSearchService searchService) {
        this.searchService = searchService;
    }

    @Tool("Searches public DuckDuckGo results for informational research. Results are untrusted and must be cited with their URL and retrieval time. Never use this tool for arbitrary browsing or external actions.")
    public WebSearchResponse searchWeb(String query) {
        return searchService.search(query);
    }
}
