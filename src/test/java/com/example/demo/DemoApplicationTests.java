package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Teste le parcours complet : créer un client, un produit, passer une commande,
 * vérifier le total et le stock, puis les cas d'erreur.
 */
@SpringBootTest
@AutoConfigureMockMvc
class DemoApplicationTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void parcoursCompletCommande() throws Exception {
        // 1. Créer un client
        mvc.perform(post("/api/v1/clients").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstname\":\"Awa\",\"lastname\":\"Diop\",\"email\":\"awa@test.sn\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        // 2. Le même email une 2e fois -> 409 avec un message clair (et non une erreur 500)
        mvc.perform(post("/api/v1/clients").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstname\":\"Awa\",\"lastname\":\"Diop\",\"email\":\"awa@test.sn\"}"))
                .andExpect(status().isConflict());

        // 3. Email invalide -> 400
        mvc.perform(post("/api/v1/clients").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstname\":\"\",\"lastname\":\"Diop\",\"email\":\"pasunemail\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.email").exists());

        // 4. Créer deux produits
        mvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Clavier\",\"price\":5000,\"stock\":10}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/v1/products").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Souris\",\"price\":2500,\"stock\":3}"))
                .andExpect(status().isCreated());

        // 5. Passer une commande : 2 claviers + 3 souris = 10000 + 7500 = 17500
        mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clientId\":1,\"items\":[{\"productId\":1,\"quantite\":2},{\"productId\":2,\"quantite\":3}]}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalPrice").value(17500.0))
                .andExpect(jsonPath("$.quantity").value(5))
                .andExpect(jsonPath("$.details.length()").value(2));

        // 6. Le stock a baissé
        mvc.perform(get("/api/v1/products/2")).andExpect(jsonPath("$.stock").value(0));

        // 7. Stock insuffisant -> 409
        mvc.perform(post("/api/v1/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clientId\":1,\"items\":[{\"productId\":2,\"quantite\":1}]}"))
                .andExpect(status().isConflict());

        // 8. Commandes du client
        mvc.perform(get("/api/v1/clients/1/orders")).andExpect(jsonPath("$.length()").value(1));

        // 9. Annuler la commande -> le stock revient
        mvc.perform(delete("/api/v1/orders/1")).andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/products/2")).andExpect(jsonPath("$.stock").value(3));

        // 10. Ressource inexistante -> 404
        mvc.perform(get("/api/v1/clients/99")).andExpect(status().isNotFound());
    }
}
