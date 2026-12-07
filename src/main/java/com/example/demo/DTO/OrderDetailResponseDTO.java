package com.example.demo.DTO;

import com.example.demo.Entity.OrderDetail;

public record OrderDetailResponseDTO(Long id, Long productId, String productName, double prix, int quantite,
                                     double sousTotal) {

    public static OrderDetailResponseDTO from(OrderDetail d) {
        return new OrderDetailResponseDTO(d.getId(), d.getProduct().getId(), d.getProduct().getName(),
                d.getPrix(), d.getQuantite(), d.getPrix() * d.getQuantite());
    }
}
