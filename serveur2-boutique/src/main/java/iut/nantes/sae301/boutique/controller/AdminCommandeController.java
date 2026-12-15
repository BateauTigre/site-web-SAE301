package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.service.CommandeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Suivi des commandes par l'administrateur : expédition des commandes payées
 * et annulation des commandes abandonnées avant paiement (le stock réservé est rendu).
 */
@Controller
public class AdminCommandeController {

    @Autowired
    private CommandeService commandeService;

    @GetMapping("/admin/commandes")
    public String liste(Model model) {
        model.addAttribute("commandes", commandeService.toutesLesCommandes());
        return "admin/commandes";
    }

    @PostMapping("/admin/commandes/{numero}/expedition")
    public String expedier(@PathVariable String numero, RedirectAttributes redirect) {
        String erreur = commandeService.expedier(numero);
        if (erreur == null) {
            redirect.addFlashAttribute("messageSucces", "Commande " + numero + " marquée comme expédiée.");
        } else {
            redirect.addFlashAttribute("messageErreur", erreur);
        }
        return "redirect:/admin/commandes";
    }

    @PostMapping("/admin/commandes/{numero}/annulation")
    public String annuler(@PathVariable String numero, RedirectAttributes redirect) {
        String erreur = commandeService.annulerParAdmin(numero);
        if (erreur == null) {
            redirect.addFlashAttribute("messageSucces", "Commande " + numero + " annulée, le stock a été rendu.");
        } else {
            redirect.addFlashAttribute("messageErreur", erreur);
        }
        return "redirect:/admin/commandes";
    }
}
