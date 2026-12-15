package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.catalogue.CatalogueIndisponibleException;
import iut.nantes.sae301.boutique.service.VitrineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Page d'accueil : bouton de connexion (dans l'en-tête), nouveautés et tendances.
 * Si le serveur 1 ne répond pas, l'accueil s'affiche quand même avec un message.
 */
@Controller
public class AccueilController {

    @Autowired
    private VitrineService vitrineService;

    @GetMapping("/")
    public String accueil(Model model) {
        try {
            VitrineService.Vitrine vitrine = vitrineService.vitrine();
            model.addAttribute("nouveautes", vitrine.nouveautes());
            model.addAttribute("tendances", vitrine.tendances());
        } catch (CatalogueIndisponibleException e) {
            model.addAttribute("catalogueIndisponible", CatalogueIndisponibleException.MESSAGE);
        }
        return "accueil";
    }
}
