package be.pethood.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.stereotype.Controller;

/**
 * Page d'accueil de PetHood.
 * @author J. Ramos do Carmo
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String index() {
        // En attendant le site public (Vue), l'accueil mène au back-office
        return "redirect:/species";
    }
}