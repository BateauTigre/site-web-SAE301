package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.boutique.catalogue.CatalogueRequeteException;
import iut.nantes.sae301.boutique.formulaire.JeuAdminFormulaire;
import iut.nantes.sae301.boutique.formulaire.RechercheFormulaire;
import iut.nantes.sae301.boutique.formulaire.Saisie;
import iut.nantes.sae301.boutique.service.AdministrationService;
import iut.nantes.sae301.commun.JeuDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Gestion du catalogue par l'administrateur : ajout, modification, suppression d'un jeu,
 * réapprovisionnement et changement de prix (besoins FI). Toutes ces actions sont des POST.
 *
 * Différence avec le cours : le projet Spring Boot du cours supprime avec un lien GET /delete/{id}.
 * Ici la suppression passe par un formulaire POST (avec jeton CSRF) : un lien piégé, un robot
 * d'indexation ou un préchargement du navigateur ne peut pas supprimer un jeu par erreur.
 */
@Controller
public class AdminJeuController {

    @Autowired
    private CatalogueClient catalogueClient;

    @Autowired
    private AdministrationService administrationService;

    @GetMapping("/admin/jeux")
    public String liste(Model model) {
        RechercheFormulaire tous = new RechercheFormulaire();
        tous.setTri("titre");
        model.addAttribute("jeux", catalogueClient.rechercher(tous).jeux());
        return "admin/jeux";
    }

    @GetMapping("/admin/jeux/nouveau")
    public String nouveau(Model model) {
        JeuAdminFormulaire formulaire = new JeuAdminFormulaire();
        formulaire.setEtat("NEUF");
        formulaire.setQuantiteStock("0");
        return afficherFormulaire(model, formulaire, null, new LinkedHashMap<>());
    }

    @PostMapping("/admin/jeux")
    public String creer(@ModelAttribute("formulaire") JeuAdminFormulaire formulaire, Model model,
                        RedirectAttributes redirect) {
        Map<String, String> erreurs = formulaire.valider();
        if (!erreurs.isEmpty()) {
            return afficherFormulaire(model, formulaire, null, erreurs);
        }
        try {
            JeuDto jeu = administrationService.creerJeu(formulaire.versDto());
            redirect.addFlashAttribute("messageSucces", "« " + jeu.titre() + " » a été ajouté au catalogue.");
            return "redirect:/admin/jeux";
        } catch (CatalogueRequeteException e) {
            model.addAttribute("messageFormulaire", e.getMessage());
            return afficherFormulaire(model, formulaire, null, erreurs);
        }
    }

    @GetMapping("/admin/jeux/{idJeu}/modifier")
    public String modifier(@PathVariable Long idJeu, Model model, RedirectAttributes redirect) {
        Optional<JeuDto> jeu = catalogueClient.jeu(idJeu);
        if (jeu.isEmpty()) {
            redirect.addFlashAttribute("messageErreur", "Ce jeu n'existe plus.");
            return "redirect:/admin/jeux";
        }
        return afficherFormulaire(model, JeuAdminFormulaire.depuis(jeu.get()), idJeu, new LinkedHashMap<>());
    }

    @PostMapping("/admin/jeux/{idJeu}")
    public String enregistrer(@PathVariable Long idJeu, @ModelAttribute("formulaire") JeuAdminFormulaire formulaire,
                              Model model, RedirectAttributes redirect) {
        Map<String, String> erreurs = formulaire.valider();
        if (!erreurs.isEmpty()) {
            return afficherFormulaire(model, formulaire, idJeu, erreurs);
        }
        try {
            JeuDto jeu = administrationService.modifierJeu(idJeu, formulaire.versDto());
            redirect.addFlashAttribute("messageSucces", "« " + jeu.titre() + " » a été modifié.");
            return "redirect:/admin/jeux";
        } catch (CatalogueRequeteException e) {
            model.addAttribute("messageFormulaire", e.getMessage());
            return afficherFormulaire(model, formulaire, idJeu, erreurs);
        }
    }

    @PostMapping("/admin/jeux/{idJeu}/suppression")
    public String supprimer(@PathVariable Long idJeu, @RequestParam(required = false) String confirmation,
                            RedirectAttributes redirect) {
        if (!"oui".equals(confirmation)) {
            redirect.addFlashAttribute("messageErreur", "Cochez la case de confirmation pour supprimer le jeu.");
            return "redirect:/admin/jeux/" + idJeu + "/modifier";
        }
        try {
            administrationService.supprimerJeu(idJeu);
            redirect.addFlashAttribute("messageSucces", "Le jeu a été retiré du catalogue.");
        } catch (CatalogueRequeteException e) {
            redirect.addFlashAttribute("messageErreur", e.getMessage());
        }
        return "redirect:/admin/jeux";
    }

    @PostMapping("/admin/jeux/{idJeu}/reapprovisionnement")
    public String reapprovisionner(@PathVariable Long idJeu, @RequestParam(required = false) String quantite,
                                   RedirectAttributes redirect) {
        try {
            Integer q = Saisie.entier(quantite);
            if (q == null) {
                throw new IllegalArgumentException("La quantité doit être un nombre entier.");
            }
            JeuDto jeu = administrationService.reapprovisionner(idJeu, q);
            redirect.addFlashAttribute("messageSucces", "« " + jeu.titre() + " » : stock porté à "
                    + jeu.quantiteStock() + " exemplaires.");
        } catch (IllegalArgumentException | CatalogueRequeteException e) {
            redirect.addFlashAttribute("messageErreur", e.getMessage());
        }
        return "redirect:/admin/jeux#jeu-" + idJeu;
    }

    @PostMapping("/admin/jeux/{idJeu}/prix")
    public String modifierPrix(@PathVariable Long idJeu, @RequestParam(required = false) String prix,
                               RedirectAttributes redirect) {
        try {
            Double p = Saisie.decimal(prix);
            if (p == null) {
                throw new IllegalArgumentException("Le prix doit être un nombre (exemple : 24,90).");
            }
            JeuDto jeu = administrationService.modifierPrix(idJeu, p);
            redirect.addFlashAttribute("messageSucces", "« " + jeu.titre() + " » : nouveau prix enregistré.");
        } catch (IllegalArgumentException | CatalogueRequeteException e) {
            redirect.addFlashAttribute("messageErreur", e.getMessage());
        }
        return "redirect:/admin/jeux#jeu-" + idJeu;
    }

    private String afficherFormulaire(Model model, JeuAdminFormulaire formulaire, Long idJeu, Map<String, String> erreurs) {
        model.addAttribute("formulaire", formulaire);
        model.addAttribute("idJeu", idJeu);
        model.addAttribute("erreurs", erreurs);
        model.addAttribute("referentiel", catalogueClient.referentiel());
        return "admin/jeu-formulaire";
    }
}
