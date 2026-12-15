package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.boutique.formulaire.Saisie;
import iut.nantes.sae301.boutique.panier.Panier;
import iut.nantes.sae301.boutique.regles.ReglesFidelite;
import iut.nantes.sae301.boutique.session.SessionUtilisateur;
import iut.nantes.sae301.commun.JeuDto;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Panier (besoin FE) : il vit dans la session HTTP, pour le visiteur comme pour le client connecté.
 * Toutes les actions qui modifient le panier sont des POST suivis d'une redirection (comme "redirect:/" du cours).
 */
@Controller
public class PanierController {

    @Autowired
    private CatalogueClient catalogueClient;

    @GetMapping("/panier")
    public String panier(HttpSession session, Model model) {
        double total = SessionUtilisateur.panier(session).calculerTotal();
        model.addAttribute("pointsEstimes", (int) Math.floor(total) * ReglesFidelite.POINTS_PAR_EURO);
        return "panier";
    }

    /**
     * Ajout d'un jeu : le prix, le titre et le stock viennent du serveur 1 (jamais du formulaire,
     * qu'un utilisateur pourrait modifier).
     */
    @PostMapping("/panier/ajouter")
    public String ajouter(@RequestParam Long idJeu, @RequestParam(required = false) String quantite,
                          @RequestParam(required = false) String retour, HttpSession session,
                          RedirectAttributes redirect) {
        String cible = "redirect:" + SessionUtilisateur.retourSur(retour == null ? "/jeux/" + idJeu : retour);
        Integer demandee = Saisie.estVide(quantite) ? Integer.valueOf(1) : Saisie.entier(quantite);
        if (demandee == null || demandee < 1 || demandee > Panier.QUANTITE_MAX_PAR_JEU) {
            redirect.addFlashAttribute("messageErreur",
                    "Choisissez une quantité entre 1 et " + Panier.QUANTITE_MAX_PAR_JEU + ".");
            return cible;
        }
        Optional<JeuDto> trouve = catalogueClient.jeu(idJeu);
        if (trouve.isEmpty()) {
            redirect.addFlashAttribute("messageErreur", "Ce jeu n'existe plus dans le catalogue.");
            return "redirect:/catalogue";
        }
        JeuDto jeu = trouve.get();
        if (jeu.enRupture()) {
            redirect.addFlashAttribute("messageErreur", "« " + jeu.titre() + " » est en rupture de stock.");
            return cible;
        }
        Panier panier = SessionUtilisateur.panier(session);
        int dejaDansLePanier = panier.quantiteDe(idJeu);
        int possible = Math.min(jeu.quantiteStock(), Panier.QUANTITE_MAX_PAR_JEU) - dejaDansLePanier;
        if (possible <= 0) {
            redirect.addFlashAttribute("messageErreur",
                    "Vous avez déjà le maximum disponible de « " + jeu.titre() + " » dans votre panier.");
            return cible;
        }
        int ajoutee = Math.min(demandee, possible);
        panier.ajouterJeu(jeu.idJeu(), jeu.titre(), jeu.etat(), jeu.image(), jeu.prix(), ajoutee);
        if (ajoutee < demandee) {
            redirect.addFlashAttribute("messageErreur", "Quantité limitée à ce qui est disponible : "
                    + ajoutee + " exemplaire(s) de « " + jeu.titre() + " » ajouté(s).");
        } else {
            redirect.addFlashAttribute("messageSucces", "« " + jeu.titre() + " » a été ajouté à votre panier.");
        }
        return cible;
    }

    @PostMapping("/panier/modifier")
    public String modifier(@RequestParam Long idJeu, @RequestParam(required = false) String quantite,
                           HttpSession session, RedirectAttributes redirect) {
        Integer nouvelle = Saisie.entier(quantite);
        if (nouvelle == null || nouvelle < 0 || nouvelle > Panier.QUANTITE_MAX_PAR_JEU) {
            redirect.addFlashAttribute("messageErreur",
                    "La quantité doit être comprise entre 0 et " + Panier.QUANTITE_MAX_PAR_JEU + ".");
            return "redirect:/panier";
        }
        SessionUtilisateur.panier(session).modifierQuantite(idJeu, nouvelle);
        redirect.addFlashAttribute("messageSucces", nouvelle == 0 ? "Le jeu a été retiré du panier." : "Quantité mise à jour.");
        return "redirect:/panier";
    }

    @PostMapping("/panier/retirer")
    public String retirer(@RequestParam Long idJeu, HttpSession session, RedirectAttributes redirect) {
        SessionUtilisateur.panier(session).retirerLigne(idJeu);
        redirect.addFlashAttribute("messageSucces", "Le jeu a été retiré du panier.");
        return "redirect:/panier";
    }

    @PostMapping("/panier/vider")
    public String vider(HttpSession session, RedirectAttributes redirect) {
        SessionUtilisateur.panier(session).vider();
        redirect.addFlashAttribute("messageSucces", "Votre panier a été vidé.");
        return "redirect:/panier";
    }
}
