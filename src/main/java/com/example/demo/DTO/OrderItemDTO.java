package com.example.demo.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

// Une ligne de la commande envoyée par le client : quel produit et combien
public record OrderItemDTO(
        @NotNull(message = "L'id du produit est obligatoire") Long productId,
        @Positive(message = "La quantité doit être supérieure à 0") int quantite
) {}
