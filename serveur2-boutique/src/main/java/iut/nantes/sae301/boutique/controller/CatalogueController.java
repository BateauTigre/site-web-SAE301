package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.boutique.formulaire.RechercheFormulaire;
import iut.nantes.sae301.boutique.service.AvisService;
import iut.nantes.sae301.boutique.session.SessionUtilisateur;
import iut.nantes.sae301.commun.CatalogueReponse;
import iut.nantes.sae301.commun.JeuDto;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Catalogue (besoins FE "consulter" et Am "filtrer") et fiche détaillée d'un jeu.
 * Chemin d'une requête : clic -> GET /catalogue?age=6&tri=prix -> ce contrôleur -> CatalogueClient
 * -> GET http://localhost:8081/api/jeux?... (serveur 1) -> JSON -> JeuDto -> catalogue.jsp.
 */
@Controller
public class CatalogueController {

    @Autowired
    private CatalogueClient catalogueClient;

    @Autowired
    private AvisService avisService;

    @GetMapping("/catalogue")
    public String catalogue(@ModelAttribute("recherche") RechercheFormulaire recherche, Model model) {
        String erreur = recherche.valider();
        CatalogueReponse reponse;
        if (erreur != null) {
            // Critères incohérents : on explique et on affiche tout le catalogue.
            model.addAttribute("messageFiltre", erreur);
            reponse = catalogueClient.rechercher(new RechercheFormulaire());
        } else {
            reponse = catalogueClient.rechercher(recherche);
        }
        // Bornes des curseurs (tout le catalogue) : prix arrondis à l'euro inférieur / supérieur.
        int prixPlancher = reponse.prixMinimum() == null ? 0 : (int) Math.floor(reponse.prixMinimum());
        int prixPlafond = reponse.prixMaximum() == null ? 100 : (int) Math.ceil(reponse.prixMaximum());
        int joueursPlancher = reponse.joueursMinimum() == null ? 1 : reponse.joueursMinimum();
        int joueursPlafond = reponse.joueursMaximum() == null ? RechercheFormulaire.JOUEURS_MAX
                : Math.min(reponse.joueursMaximum(), RechercheFormulaire.JOUEURS_MAX);
        if (erreur == null) {
            recherche.ignorerBornes(prixPlancher, prixPlafond, joueursPlancher, joueursPlafond);
        }
        model.addAttribute("prixPlancher", prixPlancher);
        model.addAttribute("prixPlafond", prixPlafond);
        model.addAttribute("joueursPlancher", joueursPlancher);
        model.addAttribute("joueursPlafond", joueursPlafond);
        model.addAttribute("jeux", reponse.jeux());
        model.addAttribute("categories", reponse.categories());
        model.addAttribute("formats", reponse.formats());
        model.addAttribute("ages", new String[]{"2", "3", "6", "12", "16", "18"});
        return "catalogue";
    }

    @GetMapping("/jeux/{idJeu}")
    public String ficheJeu(@PathVariable Long idJeu, Model model, HttpSession session, RedirectAttributes redirect) {
        Optional<JeuDto> jeu = catalogueClient.jeu(idJeu);
        if (jeu.isEmpty()) {
            redirect.addFlashAttribute("messageErreur", "Ce jeu n'existe pas ou a été retiré du catalogue.");
            return "redirect:/catalogue";
        }
        model.addAttribute("jeu", jeu.get());
        model.addAttribute("avis", avisService.avisDuJeu(idJeu));
        model.addAttribute("noteMoyenne", avisService.noteMoyenne(idJeu));
        model.addAttribute("dansLePanier", SessionUtilisateur.panier(session).quantiteDe(idJeu));
        boolean peutDonnerAvis = SessionUtilisateur.estClient(session)
                && avisService.peutDonnerAvis(SessionUtilisateur.idUtilisateur(session), idJeu);
        model.addAttribute("peutDonnerAvis", peutDonnerAvis);
        return "fiche-jeu";
    }
}
