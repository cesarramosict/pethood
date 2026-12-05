package be.pethood.service;

import be.pethood.model.Species;
import be.pethood.repository.SpeciesRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service des espèces : fait le lien entre les contrôleurs et le repository.
 *
 * @author J. Ramos do Carmo
 */
@Service
public class SpeciesService {

    // Le repository est fourni par Spring au constructeur
    private final SpeciesRepository repository;

    /**
     * Spring appelle ce constructeur et lui fournit le repository.
     */
    public SpeciesService(SpeciesRepository repository) {
        this.repository = repository;
    }

    /**
     * Retourne toutes les espèces de la base de données.
     */
    public List<Species> getAllSpecies() {
        // Le repository renvoie déjà une List triée par code
        return repository.findAllByOrderByCodeAsc();
    }

    /**
     * Retourne seulement les espèces actives.
     */
    public List<Species> getActiveSpecies() {
        return repository.findByActiveTrue();
    }
    /**
     * Retourne une espèce à partir de son id, ou null si elle n'existe pas.
     */
    public Species getSpecies(Long id) {
        return repository.findById(id).orElse(null);
    }

    /**
     * Indique si une espèce utilise déjà ce code.
     */
    public boolean codeExists(String code) {
        // findByCode renvoie null si aucune espèce n'a ce code
        return repository.findByCode(code) != null;
    }

    /**
     * Indique si une autre espèce que celle-ci utilise déjà ce code.
     */
    public boolean codeUsedByOther(String code, Long id) {
        Species other = repository.findByCode(code);

        // Le code est libre, ou c'est le code de cette même espèce
        return other != null && !other.getId().equals(id);
    }

    /**
     * Enregistre une nouvelle espèce dans la base de données.
     */
    public void addSpecies(Species species) {
        repository.save(species);
    }

    /**
     * Met à jour une espèce existante dans la base de données.
     */
    public void updateSpecies(Species species) {
        // L'objet a un id : save() fait un UPDATE au lieu d'un INSERT
        repository.save(species);
    }

    /**
     * Désactive une espèce (suppression logique) : elle reste dans la base.
     */
    public boolean deactivateSpecies(Long id) {
        Species species = getSpecies(id);

        // On vérifie que l'espèce existe avant de la modifier
        if (species != null) {
            species.setActive(false);
            repository.save(species);
            return true;
        }
        // Aucune espèce avec cet id
        return false;
    }

    /**
     * Réactive une espèce désactivée.
     */
    public boolean reactivateSpecies(Long id) {
        Species species = getSpecies(id);

        // On vérifie que l'espèce existe avant de la modifier
        if (species != null) {
            species.setActive(true);
            repository.save(species);
            return true;
        }
        // Aucune espèce avec cet id
        return false;
    }
}