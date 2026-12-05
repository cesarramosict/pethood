package be.pethood.controller;

import be.pethood.model.Species;
import be.pethood.service.SpeciesService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Contrôleur des espèces : affiche les pages liées aux espèces.
 *
 * @author J. Ramos do Carmo
 */
@Controller
public class SpeciesController {

    // Le service est fourni par Spring au constructeur
    private final SpeciesService service;

    /**
     * Spring appelle ce constructeur et lui fournit le service.
     */
    public SpeciesController(SpeciesService service) {
        this.service = service;
    }

    /**
     * Limite les champs que les formulaires peuvent remplir.
     * L'id et le statut ne viennent jamais du formulaire (protection contre le « mass assignment »).
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.setAllowedFields("code", "nameFr", "nameNl", "nameEn");
    }

    /**
     * Affiche la liste des espèces.
     */
    @GetMapping("/species")
    public String index(Model model) {
        List<Species> species = service.getAllSpecies();

        // Données envoyées à la vue
        model.addAttribute("species", species);
        model.addAttribute("title", "Liste des espèces");

        // Nom du template : templates/species/index.html
        return "species/index";
    }
    /**
     * Affiche le détail d'une espèce.
     */
    @GetMapping("/species/{id}")
    public String show(@PathVariable Long id, Model model) {
        Species species = service.getSpecies(id);

        // L'espèce n'existe pas : on renvoie une erreur 404 au lieu d'une erreur 500
        if (species == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Espèce introuvable");
        }

        // Données envoyées à la vue
        model.addAttribute("species", species);
        model.addAttribute("title", "Fiche d'une espèce");

        return "species/show";
    }
    /**
     * Affiche le formulaire de création d'une espèce.
     */
    @GetMapping("/species/create")
    public String create(Model model) {
        // Objet vide que le formulaire va remplir
        model.addAttribute("species", new Species());
        model.addAttribute("title", "Ajouter une espèce");

        return "species/create";
    }
    /**
     * Enregistre l'espèce envoyée par le formulaire.
     */
    @PostMapping("/species/create")
    public String store(@Valid @ModelAttribute("species") Species species,
                        BindingResult bindingResult, Model model) {
        // Le code doit être unique (colonne UNIQUE dans la base)
        if (service.codeExists(species.getCode())) {
            bindingResult.rejectValue("code", "duplicate", "Ce code existe déjà.");
        }

        // S'il y a des erreurs, on réaffiche le formulaire avec les messages
        if (bindingResult.hasErrors()) {
            model.addAttribute("title", "Ajouter une espèce");
            return "species/create";
        }

        service.addSpecies(species);

        // Retour à la liste après l'enregistrement
        return "redirect:/species";
    }

    /**
     * Affiche le formulaire de modification d'une espèce.
     */
    @GetMapping("/species/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        // On cherche l'espèce à modifier dans la base de données
        Species species = service.getSpecies(id);

        // L'espèce n'existe pas : on renvoie une erreur 404 au lieu d'une erreur 500
        if (species == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Espèce introuvable");
        }

        // Le formulaire sera rempli avec les données de cette espèce
        model.addAttribute("species", species);
        model.addAttribute("title", "Modifier une espèce");

        return "species/edit";
    }

    /**
     * Enregistre les modifications d'une espèce.
     */
    @PostMapping("/species/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("species") Species species,
                         BindingResult bindingResult, Model model) {
        // L'id vient de l'adresse : on le met dans l'objet
        species.setId(id);

        // Le formulaire n'envoie pas le statut : on garde celui de la base
        Species existing = service.getSpecies(id);

        // L'espèce n'existe pas : on renvoie une erreur 404 au lieu d'une erreur 500
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Espèce introuvable");
        }
        species.setActive(existing.isActive());

        // Le code doit être unique, sauf s'il s'agit du code de cette espèce
        if (service.codeUsedByOther(species.getCode(), id)) {
            bindingResult.rejectValue("code", "duplicate", "Ce code existe déjà.");
        }

        // S'il y a des erreurs, on réaffiche le formulaire avec les messages
        if (bindingResult.hasErrors()) {
            model.addAttribute("title", "Modifier une espèce");
            return "species/edit";
        }

        service.updateSpecies(species);

        // Retour à la fiche de l'espèce modifiée
        return "redirect:/species/" + id;
    }

    /**
     * Désactive une espèce (suppression logique).
     */
    @PostMapping("/species/{id}/deactivate")
    public String deactivate(@PathVariable Long id) {
        // false : aucune espèce avec cet id, on renvoie une erreur 404
        if (!service.deactivateSpecies(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Espèce introuvable");
        }

        // Retour à la liste : l'espèce apparaît avec "Non" dans la colonne Active
        return "redirect:/species";
    }

    /**
     * Réactive une espèce désactivée.
     */
    @PostMapping("/species/{id}/reactivate")
    public String reactivate(@PathVariable Long id) {
        // false : aucune espèce avec cet id, on renvoie une erreur 404
        if (!service.reactivateSpecies(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Espèce introuvable");
        }

        // Retour à la fiche : l'espèce apparaît avec "Oui"
        return "redirect:/species/" + id;
    }
}