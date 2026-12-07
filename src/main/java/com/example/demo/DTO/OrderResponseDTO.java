package com.example.demo.DTO;

import com.example.demo.Entity.Order;

import java.time.LocalDateTime;
import java.util.List;

public record OrderResponseDTO(Long id, LocalDateTime dateCommande, int quantity, double totalPrice,
                               ClientResponseDTO client, List<OrderDetailResponseDTO> details) {

    public static OrderResponseDTO from(Order order) {
        return new OrderResponseDTO(order.getId(), order.getDateCommande(), order.getQuantity(),
                order.getTotalPrice(), ClientResponseDTO.from(order.getClient()),
                order.getOrderDetails().stream().map(OrderDetailResponseDTO::from).toList());
    }
}
