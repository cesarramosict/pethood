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

    /**
     * codeUsedByOther() refuse un code seulement s'il appartient à une autre espèce.
     */
    @Test
    void codeUsedByOther_sameOtherAndUnknown() {
        // Préparation : le code "dog" appartient à l'espèce d'id 1
        Species dog = new Species();
        dog.setId(1L);
        when(repository.findByCode("dog")).thenReturn(dog);
        when(repository.findByCode("unicorn")).thenReturn(null);

        SpeciesService service = new SpeciesService(repository);

        // Même espèce : le code est le sien, il est accepté
        assertFalse(service.codeUsedByOther("dog", 1L));
        // Autre espèce : le code est déjà pris
        assertTrue(service.codeUsedByOther("dog", 2L));
        // Code inconnu : il est libre
        assertFalse(service.codeUsedByOther("unicorn", 2L));
    }

    /**
     * deactivateSpecies() désactive une espèce existante.
     */
    @Test
    void deactivateSpecies_existing_setsInactive() {
        // Préparation : l'espèce d'id 1 existe et est active
        Species dog = new Species();
        when(repository.findById(1L)).thenReturn(Optional.of(dog));

        // Action
        SpeciesService service = new SpeciesService(repository);
        boolean result = service.deactivateSpecies(1L);

        // Vérification : succès et espèce désactivée
        assertTrue(result);
        assertFalse(dog.isActive());
    }

    /**
     * deactivateSpecies() renvoie false quand l'id n'existe pas.
     */
    @Test
    void deactivateSpecies_unknownId_returnsFalse() {
        // Préparation : aucune espèce avec l'id 99
        when(repository.findById(99L)).thenReturn(Optional.empty());

        // Action
        SpeciesService service = new SpeciesService(repository);
        boolean result = service.deactivateSpecies(99L);

        // Vérification : échec signalé au contrôleur
        assertFalse(result);
    }

    /**
     * reactivateSpecies() réactive une espèce désactivée.
     */
    @Test
    void reactivateSpecies_existing_setsActive() {
        // Préparation : l'espèce d'id 1 existe et est désactivée
        Species dog = new Species();
        dog.setActive(false);
        when(repository.findById(1L)).thenReturn(Optional.of(dog));

        // Action
        SpeciesService service = new SpeciesService(repository);
        boolean result = service.reactivateSpecies(1L);

        // Vérification : succès et espèce de nouveau active
        assertTrue(result);
        assertTrue(dog.isActive());
    }
}