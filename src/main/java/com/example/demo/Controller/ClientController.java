package com.example.demo.Controller;

import com.example.demo.DTO.ClientResponseDTO;
import com.example.demo.DTO.CreateClientDTO;
import com.example.demo.DTO.OrderResponseDTO;
import com.example.demo.Services.ClientService;
import com.example.demo.Services.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;
    private final OrderService orderService;

    // POST /api/v1/clients
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponseDTO createClient(@RequestBody @Valid CreateClientDTO clientDTO) {
        return clientService.addClient(clientDTO);
    }

    // GET /api/v1/clients
    @GetMapping
    public List<ClientResponseDTO> listClients() {
        return clientService.listClients();
    }

    // GET /api/v1/clients/{id}
    @GetMapping("/{id}")
    public ClientResponseDTO getClient(@PathVariable Long id) {
        return clientService.getClient(id);
    }

    // PUT /api/v1/clients/{id}
    @PutMapping("/{id}")
    public ClientResponseDTO updateClient(@PathVariable Long id, @RequestBody @Valid CreateClientDTO clientDTO) {
        return clientService.updateClient(id, clientDTO);
    }

    // DELETE /api/v1/clients/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
    }

    // GET /api/v1/clients/{id}/orders : toutes les commandes d'un client
    @GetMapping("/{id}/orders")
    public List<OrderResponseDTO> listClientOrders(@PathVariable Long id) {
        return orderService.listOrdersByClient(id);
    }
}
