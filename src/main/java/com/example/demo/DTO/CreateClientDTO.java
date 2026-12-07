package com.example.demo.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// DTO de création / modification d'un client : ce que le front envoie dans le body JSON
public record CreateClientDTO(
        @NotBlank(message = "Le prénom est obligatoire") String firstname,
        @NotBlank(message = "Le nom est obligatoire") String lastname,
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "L'email n'est pas valide") String email
) {}
