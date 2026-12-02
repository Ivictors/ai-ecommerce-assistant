package com.victor.ecommerce.infrastructure.research;

import java.io.IOException;
import java.net.http.HttpRequest;

@FunctionalInterface
interface DuckDuckGoHttpTransport {

    HttpResponseData send(HttpRequest request) throws IOException, InterruptedException;

    record HttpResponseData(int statusCode, String body) {
    }
}
