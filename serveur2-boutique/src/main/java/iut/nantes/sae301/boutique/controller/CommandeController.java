package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.entity.Client;
import iut.nantes.sae301.boutique.entity.Commande;
import iut.nantes.sae301.boutique.entity.StatutCommande;
import iut.nantes.sae301.boutique.formulaire.Saisie;
import iut.nantes.sae301.boutique.panier.Panier;
import iut.nantes.sae301.boutique.regles.ReglesFidelite;
import iut.nantes.sae301.boutique.service.CommandeService;
import iut.nantes.sae301.boutique.service.CompteService;
import iut.nantes.sae301.boutique.service.ResultatCommande;
import iut.nantes.sae301.boutique.session.SessionUtilisateur;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Passage de commande (besoin FE) : récapitulatif -> réservation du stock -> paiement simulé.
 * L'intercepteur a déjà vérifié que la personne est un client connecté (sinon : page de connexion,
 * puis retour au panier qui est conservé dans la session).
 */
@Controller
public class CommandeController {

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private CompteService compteService;

    /** Étape 1 : adresse de livraison et choix éventuel d'un palier de points. */
    @GetMapping("/commande/validation")
    public String recapitulatif(HttpSession session, Model model, RedirectAttributes redirect) {
        Panier panier = SessionUtilisateur.panier(session);
        if (panier.estVide()) {
            redirect.addFlashAttribute("messageErreur", "Votre panier est vide : ajoutez des jeux avant de commander.");
            return "redirect:/panier";
        }
        Client client = compteService.client(SessionUtilisateur.idUtilisateur(session)).orElseThrow();
        model.addAttribute("client", client);
        model.addAttribute("adresse", client.getAdresseLivraison());
        ajouterPaliers(model, client, panier);
        return "commande-validation";
    }

    /** Étape 2 : réservation atomique du stock sur le serveur 1 et création de la commande EN_COURS. */
    @PostMapping("/commande/validation")
    public String valider(@RequestParam(required = false) String adresse, @RequestParam(required = false) String palier,
                          HttpSession session, Model model, RedirectAttributes redirect) {
        Panier panier = SessionUtilisateur.panier(session);
        Long idClient = SessionUtilisateur.idUtilisateur(session);
        Integer palierChoisi = Saisie.estVide(palier) ? Integer.valueOf(0) : Saisie.entier(palier);
        ResultatCommande resultat = commandeService.validerPanier(idClient, panier,
                palierChoisi == null ? -1 : palierChoisi, adresse);
        if (!resultat.reussie()) {
            if (resultat.panierModifie() || panier.estVide()) {
                // Stock insuffisant : le panier (conservé) a été ajusté, le client le revoit avant de recommencer.
                redirect.addFlashAttribute("messageErreur", resultat.message());
                return "redirect:/panier";
            }
            // Le formulaire est réaffiché avec l'adresse saisie et l'explication.
            Client client = compteService.client(idClient).orElseThrow();
            model.addAttribute("client", client);
            model.addAttribute("adresse", adresse);
            model.addAttribute("messageCommande", resultat.message());
            ajouterPaliers(model, client, panier);
            return "commande-validation";
        }
        panier.vider();
        return "redirect:/commande/" + resultat.commande().getNumero() + "/paiement";
    }

    /** Étape 3 : page de paiement SIMULÉ (aucune donnée bancaire n'est demandée ni stockée). */
    @GetMapping("/commande/{numero}/paiement")
    public String paiement(@PathVariable String numero, HttpSession session, Model model, RedirectAttributes redirect) {
        Optional<Commande> commande = commandeService.commandeDuClient(numero, SessionUtilisateur.idUtilisateur(session));
        if (commande.isEmpty()) {
            redirect.addFlashAttribute("messageErreur", "Cette commande n'existe pas dans votre historique.");
            return "redirect:/compte";
        }
        if (commande.get().getStatut() != StatutCommande.EN_COURS) {
            return "redirect:/compte/commandes/" + numero;
        }
        model.addAttribute("commande", commande.get());
        model.addAttribute("pointsAGagner", commande.get().calculerPointsGagnes());
        return "paiement";
    }

    @PostMapping("/commande/{numero}/paiement")
    public String payer(@PathVariable String numero, HttpSession session, RedirectAttributes redirect) {
        String erreur = commandeService.payer(numero, SessionUtilisateur.idUtilisateur(session));
        if (erreur != null) {
            redirect.addFlashAttribute("messageErreur", erreur);
            return "redirect:/compte";
        }
        redirect.addFlashAttribute("messageSucces", "Paiement accepté. Merci pour votre commande !");
        return "redirect:/compte/commandes/" + numero;
    }

    /** Annulation d'une commande non payée : le stock réservé est rendu au serveur 1. */
    @PostMapping("/commande/{numero}/annulation")
    public String annuler(@PathVariable String numero, HttpSession session, RedirectAttributes redirect) {
        String erreur = commandeService.annuler(numero, SessionUtilisateur.idUtilisateur(session));
        if (erreur != null) {
            redirect.addFlashAttribute("messageErreur", erreur);
        } else {
            redirect.addFlashAttribute("messageSucces", "La commande " + numero + " a été annulée.");
        }
        return "redirect:/compte";
    }

    private void ajouterPaliers(Model model, Client client, Panier panier) {
        double total = panier.calculerTotal();
        model.addAttribute("palier1", ReglesFidelite.PALIER_1_POINTS);
        model.addAttribute("palier2", ReglesFidelite.PALIER_2_POINTS);
        model.addAttribute("reduction1", ReglesFidelite.PALIER_1_REDUCTION);
        model.addAttribute("reduction2", ReglesFidelite.PALIER_2_REDUCTION);
        model.addAttribute("palier1Possible", client.getPointsFidelite() >= ReglesFidelite.PALIER_1_POINTS
                && ReglesFidelite.PALIER_1_REDUCTION < total);
        model.addAttribute("palier2Possible", client.getPointsFidelite() >= ReglesFidelite.PALIER_2_POINTS
                && ReglesFidelite.PALIER_2_REDUCTION < total);
        model.addAttribute("pointsEstimes", (int) Math.floor(total) * ReglesFidelite.POINTS_PAR_EURO);
    }
}
