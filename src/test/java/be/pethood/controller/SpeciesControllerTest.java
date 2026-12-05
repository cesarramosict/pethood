package be.pethood.controller;

import be.pethood.service.SpeciesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Tests de la couche web des espèces (sans base de données).
 *
 * @author J. Ramos do Carmo
 */
@WebMvcTest(SpeciesController.class)
class SpeciesControllerTest {

    // Simule un navigateur qui envoie des requêtes au contrôleur
    @Autowired
    private MockMvc mockMvc;

    // Faux service : il répond ce que chaque test lui demande
    @MockitoBean
    private SpeciesService service;

    /**
     * La page /species répond correctement et affiche la liste.
     */
    @Test
    void index_returnsListPage() throws Exception {
        // Action : un navigateur demande la page /species
        mockMvc.perform(get("/species"))
                // Vérification : réponse 200 (OK) et bon template
                .andExpect(status().isOk())
                .andExpect(view().name("species/index"));
    }

    /**
     * Une espèce inexistante renvoie une erreur 404.
     */
    @Test
    void show_unknownId_returns404() throws Exception {
        // Préparation : le faux service ne trouve aucune espèce avec l'id 99
        when(service.getSpecies(99L)).thenReturn(null);

        // Action et vérification : réponse 404 (Not Found)
        mockMvc.perform(get("/species/99"))
                .andExpect(status().isNotFound());
    }
}

