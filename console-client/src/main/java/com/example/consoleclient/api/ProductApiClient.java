package com.example.consoleclient.api;

import com.example.consoleclient.model.Product;
import com.example.consoleclient.model.ProductInput;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

// The HTTP layer: one method per CRUD operation, each mapping to one endpoint of product-service.
// This plays the same role an Angular service using HttpClient plays in a frontend app.
public class ProductApiClient {

    private final URI baseUri;
    private final HttpClient http;
    private final ObjectMapper mapper = new ObjectMapper();

    public ProductApiClient(URI baseUri) {
        // Strip a trailing slash so that baseUri + "/" + id is always a valid URL
        this.baseUri = URI.create(baseUri.toString().replaceAll("/+$", ""));
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    // GET /api/products
    public List<Product> findAll() {
        String body = send(builder(baseUri).GET().build());
        return parse(body, new TypeReference<List<Product>>() {});
    }

    // GET /api/products/{id}
    public Product findById(long id) {
        String body = send(builder(uriFor(id)).GET().build());
        return parse(body, new TypeReference<Product>() {});
    }

    // POST /api/products
    public Product create(ProductInput input) {
        HttpRequest request = jsonBuilder(baseUri)
                .POST(HttpRequest.BodyPublishers.ofString(toJson(input)))
                .build();
        return parse(send(request), new TypeReference<Product>() {});
    }

    // PUT /api/products/{id}
    public Product update(long id, ProductInput input) {
        HttpRequest request = jsonBuilder(uriFor(id))
                .PUT(HttpRequest.BodyPublishers.ofString(toJson(input)))
                .build();
        return parse(send(request), new TypeReference<Product>() {});
    }

    // DELETE /api/products/{id}
    public void delete(long id) {
        send(builder(uriFor(id)).DELETE().build());
    }

    private URI uriFor(long id) {
        return URI.create(baseUri + "/" + id);
    }

    private HttpRequest.Builder builder(URI uri) {
        return HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json");
    }

    private HttpRequest.Builder jsonBuilder(URI uri) {
        return builder(uri).header("Content-Type", "application/json");
    }

    // Sends the request and returns the body. Turns HTTP errors and network failures into ApiException.
    private String send(HttpRequest request) {
        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new ApiException("Cannot reach product-service at " + baseUri + ". Is it running?", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException("The request was interrupted", e);
        }

        int status = response.statusCode();
        if (status >= 400) {
            throw new ApiException(status, describeError(response.body(), status));
        }
        return response.body();
    }

    // The backend returns ProblemDetail JSON: {"status":..., "detail":"...", "errors":{"field":"msg"}}
    private String describeError(String body, int status) {
        try {
            JsonNode node = mapper.readTree(body);
            String detail = node.path("detail").asText("");
            JsonNode errors = node.path("errors");

            StringBuilder message = new StringBuilder(detail.isBlank() ? "Request failed (HTTP " + status + ")" : detail);
            if (errors.isObject()) {
                errors.fields().forEachRemaining(field ->
                        message.append("\n  - ").append(field.getKey()).append(": ").append(field.getValue().asText()));
            }
            return message.toString();
        } catch (JsonProcessingException e) {
            return "HTTP " + status + ": " + body;
        }
    }

    private <T> T parse(String body, TypeReference<T> type) {
        try {
            return mapper.readValue(body, type);
        } catch (JsonProcessingException e) {
            throw new ApiException("Unexpected response from the server: " + e.getMessage(), e);
        }
    }

    private String toJson(ProductInput input) {
        try {
            return mapper.writeValueAsString(input);
        } catch (JsonProcessingException e) {
            throw new ApiException("Could not build the request body", e);
        }
    }
}
