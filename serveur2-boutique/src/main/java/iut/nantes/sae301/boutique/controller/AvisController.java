package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.formulaire.Saisie;
import iut.nantes.sae301.boutique.service.AvisService;
import iut.nantes.sae301.boutique.session.SessionUtilisateur;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Avis et notes (besoin Am) : seulement pour un client qui a acheté le jeu ;
 * la moyenne affichée est recalculée à chaque affichage de la fiche.
 */
@Controller
public class AvisController {

    @Autowired
    private AvisService avisService;

    @PostMapping("/avis")
    public String publier(@RequestParam Long idJeu, @RequestParam(required = false) String note,
                          @RequestParam(required = false) String commentaire, HttpSession session,
                          RedirectAttributes redirect) {
        String erreur = avisService.publier(SessionUtilisateur.idUtilisateur(session), idJeu,
                Saisie.entier(note), commentaire);
        if (erreur != null) {
            redirect.addFlashAttribute("messageErreur", erreur);
            redirect.addFlashAttribute("commentaireSaisi", commentaire);
        } else {
            redirect.addFlashAttribute("messageSucces", "Merci, votre avis est publié.");
        }
        return "redirect:/jeux/" + idJeu + "#avis";
    }
}
