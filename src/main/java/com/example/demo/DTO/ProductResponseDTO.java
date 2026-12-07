package com.example.demo.DTO;

import com.example.demo.Entity.Product;

public record ProductResponseDTO(Long id, String name, String description, double price, int stock) {

    public static ProductResponseDTO from(Product product) {
        return new ProductResponseDTO(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getStock());
    }
}
