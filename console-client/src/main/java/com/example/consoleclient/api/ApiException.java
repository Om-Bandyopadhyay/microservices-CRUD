package com.example.consoleclient.api;

// Any failure when talking to product-service: server error, validation error, not found, or unreachable.
public class ApiException extends RuntimeException {

    // HTTP status code if the server replied; null if we never got a reply (e.g. service is down)
    private final Integer statusCode;

    public ApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = null;
    }

    public ApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public Integer getStatusCode() {
        return statusCode;
    }
}
