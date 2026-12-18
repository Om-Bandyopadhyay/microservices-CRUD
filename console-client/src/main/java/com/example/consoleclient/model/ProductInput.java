package com.example.consoleclient.model;

import java.math.BigDecimal;

// The JSON body sent for create and update. It has no id: the server assigns it on create,
// and takes it from the URL on update.
public record ProductInput(String name, String description, BigDecimal price, Integer quantity) {
}
