package com.example.demo.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Table d'association entre Order et Product (order_details au tableau).
 * Elle porte le prix unitaire au moment de l'achat et la quantité commandée.
 */
@Entity
@Table(name = "order_details")
@NoArgsConstructor
@Getter
@Setter
public class OrderDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Prix unitaire copié depuis le produit : si le prix du produit change plus tard,
    // l'historique de la commande reste juste.
    @Column(nullable = false)
    private double prix;

    @Column(nullable = false)
    private int quantite;

    @ManyToOne(optional = false)
    @JoinColumn(name = "order_id")
    private Order order;

    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id")
    private Product product;
}
