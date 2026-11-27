package com.example.productservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entité Product.
 * <ul>
 *   <li>@Data : génère automatiquement les getters, setters et toString().</li>
 *   <li>@AllArgsConstructor : génère un constructeur avec tous les arguments.</li>
 *   <li>@NoArgsConstructor : génère un constructeur sans argument.</li>
 * </ul>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    private Long id;
    private String name;
    private double price;
}
