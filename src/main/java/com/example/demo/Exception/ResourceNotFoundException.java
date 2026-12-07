package com.example.demo.Exception;

// Levée quand on cherche un élément (client, produit, commande) qui n'existe pas -> HTTP 404
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
