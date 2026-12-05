package be.pethood.service;

import be.pethood.model.Species;
import be.pethood.repository.SpeciesRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Tests unitaires du service des espèces (sans Spring ni base de données).
 *
 * @author J. Ramos do Carmo
 */
@ExtendWith(MockitoExtension.class)
class SpeciesServiceTest {

    // Faux repository : il répond ce que chaque test lui demande
    @Mock
    private SpeciesRepository repository;

    /**
     * getAllSpecies() renvoie la liste triée fournie par le repository.
     */
    @Test
    void getAllSpecies_returnsRepositoryList() {
        // Préparation : le faux repository renvoie une liste connue
        List<Species> list = List.of(new Species(), new Species());
        when(repository.findAllByOrderByCodeAsc()).thenReturn(list);

        // Action : on appelle la méthode testée
        SpeciesService service = new SpeciesService(repository);
        List<Species> result = service.getAllSpecies();

        // Vérification : le service renvoie la liste du repository
        assertEquals(list, result);

    }

    /**
     * getSpecies() renvoie null quand l'id n'existe pas.
     */
    @Test
    void getSpecies_unknownId_returnsNull() {
        // Préparation : le faux repository ne trouve rien pour l'id 99
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Action
        SpeciesService service = new SpeciesService(repository);
        Species result = service.getSpecies(99L);

        // Vérification : aucune espèce
        assertNull(result);
    }

    /**
     * codeExists() indique si une espèce utilise déjà ce code.
     */
    @Test
    void codeExists_knownAndUnknownCode() {
        // Préparation : "dog" existe, "unicorn" n'existe pas
        when(repository.findByCode("dog")).thenReturn(new Species());
        when(repository.findByCode("unicorn")).thenReturn(null);

        // Action
        SpeciesService service = new SpeciesService(repository);

        // Vérification
        assertTrue(service.codeExists("dog"));
        assertFalse(service.codeExists("unicorn"));
    }
}