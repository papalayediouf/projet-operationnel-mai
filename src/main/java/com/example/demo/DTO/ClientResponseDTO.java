package com.example.demo.DTO;

import com.example.demo.Entity.Client;

// DTO de réponse : ce que l'API renvoie (sans la liste des commandes, pour éviter les boucles JSON)
public record ClientResponseDTO(Long id, String firstname, String lastname, String email) {

    public static ClientResponseDTO from(Client client) {
        return new ClientResponseDTO(client.getId(), client.getFirstname(), client.getLastname(), client.getEmail());
    }
}
