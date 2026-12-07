package com.example.demo.Services;

import com.example.demo.DTO.CreateOrderDTO;
import com.example.demo.DTO.OrderItemDTO;
import com.example.demo.DTO.OrderResponseDTO;
import com.example.demo.Entity.Client;
import com.example.demo.Entity.Order;
import com.example.demo.Entity.OrderDetail;
import com.example.demo.Entity.Product;
import com.example.demo.Exception.BusinessException;
import com.example.demo.Exception.ResourceNotFoundException;
import com.example.demo.Repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ClientService clientService;
    private final ProductService productService;

    /**
     * Crée une commande avec ses lignes (order_details).
     * Tout se fait dans UNE transaction : si un produit manque de stock, rien n'est enregistré.
     */
    @Transactional
    public OrderResponseDTO createOrder(CreateOrderDTO dto) {
        Client client = clientService.findClient(dto.clientId());

        Order order = new Order();
        order.setClient(client);
        order.setDateCommande(LocalDateTime.now());

        int totalQuantity = 0;
        double totalPrice = 0;

        for (OrderItemDTO item : dto.items()) {
            Product product = productService.findProduct(item.productId());

            if (product.getStock() < item.quantite()) {
                throw new BusinessException("Stock insuffisant pour " + product.getName()
                        + " (disponible : " + product.getStock() + ", demandé : " + item.quantite() + ")");
            }
            // On retire du stock la quantité commandée
            product.setStock(product.getStock() - item.quantite());

            OrderDetail detail = new OrderDetail();
            detail.setProduct(product);
            detail.setPrix(product.getPrice()); // prix figé au moment de la commande
            detail.setQuantite(item.quantite());
            order.addOrderDetail(detail);

            totalQuantity += item.quantite();
            totalPrice += product.getPrice() * item.quantite();
        }

        order.setQuantity(totalQuantity);
        order.setTotalPrice(totalPrice);

        // cascade = ALL sur orderDetails : les lignes sont enregistrées avec la commande
        return OrderResponseDTO.from(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> listOrders() {
        return orderRepository.findAll().stream().map(OrderResponseDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponseDTO getOrder(Long id) {
        return OrderResponseDTO.from(findOrder(id));
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> listOrdersByClient(Long clientId) {
        clientService.findClient(clientId); // 404 si le client n'existe pas
        return orderRepository.findByClientId(clientId).stream().map(OrderResponseDTO::from).toList();
    }

    /** Annule une commande : on remet les produits en stock puis on la supprime. */
    @Transactional
    public void deleteOrder(Long id) {
        Order order = findOrder(id);
        for (OrderDetail detail : order.getOrderDetails()) {
            Product product = detail.getProduct();
            product.setStock(product.getStock() + detail.getQuantite());
        }
        // On retire aussi la commande de la liste du client pour garder les deux côtés cohérents
        order.getClient().getOrders().remove(order);
        orderRepository.delete(order);
    }

    private Order findOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commande introuvable avec l'id " + id));
    }
}
