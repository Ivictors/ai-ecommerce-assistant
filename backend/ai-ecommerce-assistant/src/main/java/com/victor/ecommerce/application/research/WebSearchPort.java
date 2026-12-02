package com.victor.ecommerce.application.research;

public interface WebSearchPort {

    WebSearchResponse search(String query, int maxResults);
}
