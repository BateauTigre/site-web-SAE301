package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.entity.Client;
import iut.nantes.sae301.boutique.entity.Commande;
import iut.nantes.sae301.boutique.entity.Utilisateur;
import iut.nantes.sae301.boutique.formulaire.InscriptionFormulaire;
import iut.nantes.sae301.boutique.regles.ReglesFidelite;
import iut.nantes.sae301.boutique.service.CommandeService;
import iut.nantes.sae301.boutique.service.CompteService;
import iut.nantes.sae301.boutique.service.ServiceDon;
import iut.nantes.sae301.boutique.session.SessionUtilisateur;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Comptes : inscription (avec consentement RGPD), connexion, déconnexion, espace client,
 * facture, modification des coordonnées et droit à l'oubli.
 */
@Controller
public class CompteController {

    @Autowired
    private CompteService compteService;

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private ServiceDon serviceDon;

    // ------------------------------------------------------------------ inscription

    @GetMapping("/inscription")
    public String inscription(Model model, @RequestParam(required = false) String retour) {
        model.addAttribute("formulaire", new InscriptionFormulaire());
        model.addAttribute("erreurs", new LinkedHashMap<String, String>());
        model.addAttribute("retour", SessionUtilisateur.retourSur(retour));
        return "inscription";
    }

    /**
     * En cas d'erreur, le formulaire est réaffiché avec les valeurs saisies (sauf les mots de passe)
     * et un message sous chaque champ concerné.
     */
    @PostMapping("/inscription")
    public String inscrire(@ModelAttribute("formulaire") InscriptionFormulaire formulaire,
                           @RequestParam(required = false) String retour, Model model,
                           HttpServletRequest request, RedirectAttributes redirect) {
        Map<String, String> erreurs = new LinkedHashMap<>();
        Optional<Client> client = compteService.inscrire(formulaire, erreurs);
        if (client.isEmpty()) {
            formulaire.setMotDePasse(null);
            formulaire.setConfirmation(null);
            model.addAttribute("erreurs", erreurs);
            model.addAttribute("retour", SessionUtilisateur.retourSur(retour));
            return "inscription";
        }
        SessionUtilisateur.connecter(request, client.get(), compteService.nomAffiche(client.get()));
        redirect.addFlashAttribute("messageSucces", "Bienvenue " + client.get().getPrenom()
                + " ! Votre compte est créé et vous êtes connecté.");
        return "redirect:" + SessionUtilisateur.retourSur(retour);
    }

    // ------------------------------------------------------------------ connexion

    @GetMapping("/connexion")
    public String connexion(@RequestParam(required = false) String retour,
                            @CookieValue(name = PageController.COOKIE_DERNIER_LOGIN, required = false) String dernierLogin,
                            Model model) {
        model.addAttribute("retour", SessionUtilisateur.retourSur(retour));
        if (dernierLogin != null && !dernierLogin.isBlank()) {
            model.addAttribute("login", URLDecoder.decode(dernierLogin, StandardCharsets.UTF_8));
            model.addAttribute("seSouvenir", true);
        }
        return "connexion";
    }

    @PostMapping("/connexion")
    public String seConnecter(@RequestParam(required = false) String login,
                              @RequestParam(required = false) String motDePasse,
                              @RequestParam(required = false) String seSouvenir,
                              @RequestParam(required = false) String retour,
                              @CookieValue(name = PageController.COOKIE_CONSENTEMENT, required = false) String consentement,
                              HttpServletRequest request, HttpServletResponse response,
                              Model model, RedirectAttributes redirect) {
        Optional<Utilisateur> utilisateur = compteService.authentifier(login, motDePasse);
        if (utilisateur.isEmpty()) {
            // Message volontairement identique pour un login inconnu ou un mauvais mot de passe.
            model.addAttribute("messageConnexion", "Adresse e-mail ou mot de passe incorrect.");
            model.addAttribute("login", login);
            model.addAttribute("retour", SessionUtilisateur.retourSur(retour));
            return "connexion";
        }
        Utilisateur u = utilisateur.get();
        SessionUtilisateur.connecter(request, u, compteService.nomAffiche(u));

        // Cookie de confort : seulement si le visiteur a accepté les cookies ET coché la case.
        if ("accepte".equals(consentement) && seSouvenir != null) {
            response.addCookie(PageController.creerCookie(PageController.COOKIE_DERNIER_LOGIN,
                    URLEncoder.encode(u.getLogin(), StandardCharsets.UTF_8), 30 * 24 * 3600));
        } else {
            response.addCookie(PageController.creerCookie(PageController.COOKIE_DERNIER_LOGIN, "", 0));
        }
        redirect.addFlashAttribute("messageSucces", "Vous êtes connecté.");
        if (SessionUtilisateur.ROLE_ADMIN.equals(u.getRole())) {
            return "redirect:/admin";
        }
        return "redirect:" + SessionUtilisateur.retourSur(retour);
    }

    /** Déconnexion en POST : un simple lien ou une image piégée ne peut pas déconnecter l'utilisateur. */
    @PostMapping("/deconnexion")
    public String deconnexion(HttpServletRequest request, RedirectAttributes redirect) {
        SessionUtilisateur.deconnecter(request);
        redirect.addFlashAttribute("messageSucces", "Vous êtes déconnecté. À bientôt !");
        return "redirect:/";
    }

    // ------------------------------------------------------------------ espace client

    @GetMapping("/compte")
    public String compte(HttpSession session, Model model) {
        Long idClient = SessionUtilisateur.idUtilisateur(session);
        Client client = compteService.client(idClient).orElseThrow();
        model.addAttribute("client", client);
        model.addAttribute("commandes", commandeService.historique(idClient));
        model.addAttribute("dons", serviceDon.donsDuClient(idClient));
        model.addAttribute("palier1", ReglesFidelite.PALIER_1_POINTS);
        model.addAttribute("palier2", ReglesFidelite.PALIER_2_POINTS);
        model.addAttribute("reduction1", ReglesFidelite.PALIER_1_REDUCTION);
        model.addAttribute("reduction2", ReglesFidelite.PALIER_2_REDUCTION);
        return "compte";
    }

    @GetMapping("/compte/commandes/{numero}")
    public String facture(@PathVariable String numero, HttpSession session, Model model, RedirectAttributes redirect) {
        Optional<Commande> commande = commandeService.commandeDuClient(numero, SessionUtilisateur.idUtilisateur(session));
        if (commande.isEmpty()) {
            redirect.addFlashAttribute("messageErreur", "Cette commande n'existe pas dans votre historique.");
            return "redirect:/compte";
        }
        model.addAttribute("commande", commande.get());
        return "facture";
    }

    @PostMapping("/compte/coordonnees")
    public String modifierCoordonnees(@RequestParam(required = false) String adresse,
                                      @RequestParam(required = false) String telephone,
                                      HttpSession session, RedirectAttributes redirect) {
        String erreur = compteService.modifierCoordonnees(SessionUtilisateur.idUtilisateur(session), adresse, telephone);
        if (erreur != null) {
            redirect.addFlashAttribute("messageErreur", erreur);
        } else {
            redirect.addFlashAttribute("messageSucces", "Vos coordonnées ont été mises à jour.");
        }
        return "redirect:/compte";
    }

    /** Droit à l'oubli (RGPD) : mot de passe redemandé, puis anonymisation et déconnexion. */
    @PostMapping("/compte/suppression")
    public String supprimerCompte(@RequestParam(required = false) String motDePasse, HttpServletRequest request,
                                  HttpSession session, RedirectAttributes redirect) {
        if (motDePasse == null || !compteService.exercerDroitALOubli(SessionUtilisateur.idUtilisateur(session), motDePasse)) {
            redirect.addFlashAttribute("messageErreur", "Mot de passe incorrect : votre compte n'a pas été supprimé.");
            return "redirect:/compte";
        }
        SessionUtilisateur.deconnecter(request);
        redirect.addFlashAttribute("messageSucces",
                "Vos données personnelles ont été supprimées. Vos commandes sont conservées de façon anonyme.");
        return "redirect:/";
    }
}
