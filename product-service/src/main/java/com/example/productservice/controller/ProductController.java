package com.example.productservice.controller;

import com.example.productservice.model.Product;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * API REST des produits.
 * <ul>
 *   <li>@RestController : indique que cette classe expose des API REST.</li>
 *   <li>@RequestMapping("/products") : définit l'URL de base de l'API.</li>
 *   <li>@GetMapping : expose des endpoints accessibles en HTTP GET.</li>
 * </ul>
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    @GetMapping
    public List<Product> getAllProducts() {
        return Arrays.asList(
                new Product(1L, "Laptop", 1200.50),
                new Product(2L, "Smartphone", 750.99)
        );
    }

    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
        return new Product(id, "Sample Product", 100.0);
    }
}
