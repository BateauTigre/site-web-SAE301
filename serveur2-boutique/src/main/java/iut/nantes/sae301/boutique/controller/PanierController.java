package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.boutique.catalogue.CatalogueIndisponibleException;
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
        model.addAttribute("pointsEstimes", ReglesFidelite.pointsPour(total));
        return "panier";
    }

    /**
     * Ajout d'un jeu : le prix, le titre et le stock viennent du serveur 1 (jamais du formulaire,
     * qu'un utilisateur pourrait modifier). On ne met jamais plus d'exemplaires que le stock du magasin.
     */
    @PostMapping("/panier/ajouter")
    public String ajouter(@RequestParam Long idJeu, @RequestParam(required = false) String quantite,
                          @RequestParam(required = false) String retour, HttpSession session,
                          RedirectAttributes redirect) {
        String cible = "redirect:" + SessionUtilisateur.retourSur(retour == null ? "/jeux/" + idJeu : retour);
        Integer demandee = Saisie.estVide(quantite) ? Integer.valueOf(1) : Saisie.entier(quantite);
        if (demandee == null || demandee < 1) {
            redirect.addFlashAttribute("messageErreur", "Choisissez une quantité d'au moins 1.");
            return cible;
        }
        Optional<JeuDto> trouve = catalogueClient.jeu(idJeu);
        if (trouve.isEmpty()) {
            redirect.addFlashAttribute("messageErreur", "Ce jeu n'existe plus dans le catalogue.");
            return "redirect:/catalogue";
        }
        JeuDto jeu = trouve.get();
        Panier panier = SessionUtilisateur.panier(session);
        panier.mettreAJourStock(idJeu, jeu.quantiteStock());
        if (jeu.enRupture()) {
            redirect.addFlashAttribute("messageErreur", "« " + jeu.titre() + " » est en rupture de stock.");
            return cible;
        }
        int possible = jeu.quantiteStock() - panier.quantiteDe(idJeu);
        if (possible <= 0) {
            redirect.addFlashAttribute("messageErreur", "Tous les exemplaires disponibles de « " + jeu.titre()
                    + " » sont déjà dans votre panier.");
            return cible;
        }
        int ajoutee = Math.min(demandee, possible);
        panier.ajouterJeu(jeu.idJeu(), jeu.titre(), jeu.etat(), jeu.image(), jeu.prix(), ajoutee, jeu.quantiteStock());
        if (ajoutee < demandee) {
            redirect.addFlashAttribute("messageErreur", "Quantité limitée au stock du magasin : "
                    + ajoutee + " exemplaire" + (ajoutee > 1 ? "s" : "") + " de « " + jeu.titre() + " » ajouté"
                    + (ajoutee > 1 ? "s" : "") + ".");
        } else {
            redirect.addFlashAttribute("messageSucces", "« " + jeu.titre() + " » a été ajouté à votre panier.");
        }
        return cible;
    }

    /**
     * Nouvelle quantité d'une ligne. Le stock est redemandé au serveur 1 (il a pu changer depuis l'ajout) ;
     * si le serveur 1 ne répond pas, on garde le stock connu lors de l'ajout.
     */
    @PostMapping("/panier/modifier")
    public String modifier(@RequestParam Long idJeu, @RequestParam(required = false) String quantite,
                           HttpSession session, RedirectAttributes redirect) {
        Integer nouvelle = Saisie.entier(quantite);
        if (nouvelle == null || nouvelle < 0) {
            redirect.addFlashAttribute("messageErreur", "La quantité doit être un nombre entier positif (0 retire le jeu).");
            return "redirect:/panier";
        }
        Panier panier = SessionUtilisateur.panier(session);
        try {
            Optional<JeuDto> jeu = catalogueClient.jeu(idJeu);
            panier.mettreAJourStock(idJeu, jeu.isPresent() ? jeu.get().quantiteStock() : 0);
        } catch (CatalogueIndisponibleException e) {
            // stock connu lors de l'ajout au panier : la réservation à la commande vérifiera de toute façon
        }
        if (panier.quantiteDe(idJeu) == 0 && nouvelle > 0) {
            redirect.addFlashAttribute("messageErreur", "Ce jeu n'est plus disponible : il a été retiré du panier.");
            return "redirect:/panier";
        }
        try {
            panier.modifierQuantite(idJeu, nouvelle);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("messageErreur", e.getMessage());
            return "redirect:/panier";
        }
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
