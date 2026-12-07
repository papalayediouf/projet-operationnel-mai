package com.example.demo.Services;

import com.example.demo.DTO.ClientResponseDTO;
import com.example.demo.DTO.CreateClientDTO;
import com.example.demo.Entity.Client;
import com.example.demo.Exception.BusinessException;
import com.example.demo.Exception.ResourceNotFoundException;
import com.example.demo.Repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClientService {

    private final ClientRepository clientRepository;

    @Transactional
    public ClientResponseDTO addClient(CreateClientDTO dto) {
        // On vérifie l'unicité de l'email AVANT d'insérer, pour renvoyer un message clair
        if (clientRepository.existsByEmail(dto.email())) {
            throw new BusinessException("Un client avec l'email " + dto.email() + " existe déjà");
        }
        Client client = new Client();
        client.setFirstname(dto.firstname());
        client.setLastname(dto.lastname());
        client.setEmail(dto.email());
        return ClientResponseDTO.from(clientRepository.save(client));
    }

    @Transactional(readOnly = true)
    public List<ClientResponseDTO> listClients() {
        return clientRepository.findAll().stream().map(ClientResponseDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public ClientResponseDTO getClient(Long id) {
        return ClientResponseDTO.from(findClient(id));
    }

    @Transactional
    public ClientResponseDTO updateClient(Long id, CreateClientDTO dto) {
        Client client = findClient(id);
        if (clientRepository.existsByEmailAndIdNot(dto.email(), id)) {
            throw new BusinessException("Un autre client utilise déjà l'email " + dto.email());
        }
        client.setFirstname(dto.firstname());
        client.setLastname(dto.lastname());
        client.setEmail(dto.email());
        return ClientResponseDTO.from(clientRepository.save(client));
    }

    @Transactional
    public void deleteClient(Long id) {
        clientRepository.delete(findClient(id));
    }

    // Méthode utilitaire réutilisée par OrderService
    public Client findClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable avec l'id " + id));
    }
}
