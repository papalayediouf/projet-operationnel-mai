package com.example.demo.Entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
// "order" est un mot réservé en SQL (ORDER BY), on nomme donc la table "orders"
@Table(name = "orders")
@NoArgsConstructor
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateCommande;

    // Nombre total d'articles dans la commande (somme des quantités des lignes)
    private int quantity;

    // Montant total de la commande (somme prix x quantité des lignes)
    private double totalPrice;

    // Plusieurs commandes (*) appartiennent à un client (1)
    @ManyToOne(optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    // Une commande (1) contient plusieurs lignes (*) : la table order_details
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderDetail> orderDetails = new ArrayList<>();

    public void addOrderDetail(OrderDetail detail) {
        orderDetails.add(detail);
        detail.setOrder(this);
    }
}
