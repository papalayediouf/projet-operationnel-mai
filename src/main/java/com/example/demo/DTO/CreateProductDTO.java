package com.example.demo.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record CreateProductDTO(
        @NotBlank(message = "Le nom du produit est obligatoire") String name,
        String description,
        @Positive(message = "Le prix doit être supérieur à 0") double price,
        @PositiveOrZero(message = "Le stock ne peut pas être négatif") int stock
) {}
