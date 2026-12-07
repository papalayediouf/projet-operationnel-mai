package com.example.demo.DTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CreateOrderDTO(
        @NotNull(message = "L'id du client est obligatoire") Long clientId,
        @NotEmpty(message = "La commande doit contenir au moins un produit") List<@Valid OrderItemDTO> items
) {}
