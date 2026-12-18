package com.example.consoleclient.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

// A product as returned by product-service (the JSON response body).
// Records are immutable data classes, similar to C# records.
@JsonIgnoreProperties(ignoreUnknown = true) // don't fail if the server adds new fields later
public record Product(Long id, String name, String description, BigDecimal price, Integer quantity) {
}
