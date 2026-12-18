package com.example.productservice.exception;

// Thrown when a product id does not exist. GlobalExceptionHandler turns it into HTTP 404.
public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("Product with id " + id + " was not found");
    }
}
