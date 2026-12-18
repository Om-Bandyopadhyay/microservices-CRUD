package com.example.productservice.repository;

import com.example.productservice.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data generates the implementation at runtime. JpaRepository already provides:
// save(), findById(), findAll(), deleteById(), existsById(), ... so no SQL is written by hand.
public interface ProductRepository extends JpaRepository<Product, Long> {
}
