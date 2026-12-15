package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.boutique.catalogue.CatalogueIndisponibleException;
import iut.nantes.sae301.boutique.catalogue.CatalogueRequeteException;
import iut.nantes.sae301.boutique.entity.StatutCommande;
import iut.nantes.sae301.boutique.entity.StatutDon;
import iut.nantes.sae301.boutique.formulaire.Saisie;
import iut.nantes.sae301.boutique.repository.CommandeRepository;
import iut.nantes.sae301.boutique.repository.FicheDonRepository;
import iut.nantes.sae301.boutique.service.AdministrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Accueil de l'espace administrateur : alertes de stock (pattern Observer côté serveur 1),
 * réglage du seuil d'alerte et compteurs des tâches à traiter.
 * L'accès est réservé au rôle ADMIN par ControleAccesInterceptor.
 */
@Controller
public class AdminController {

    @Autowired
    private CatalogueClient catalogueClient;

    @Autowired
    private AdministrationService administrationService;

    @Autowired
    private CommandeRepository commandeRepository;

    @Autowired
    private FicheDonRepository ficheDonRepository;

    @GetMapping("/admin")
    public String accueil(Model model) {
        try {
            model.addAttribute("alertes", catalogueClient.alertes());
        } catch (CatalogueIndisponibleException e) {
            model.addAttribute("catalogueIndisponible", CatalogueIndisponibleException.MESSAGE);
        }
        model.addAttribute("commandesAPayer", commandeRepository.countByStatut(StatutCommande.EN_COURS));
        model.addAttribute("commandesAExpedier", commandeRepository.countByStatut(StatutCommande.PAYEE));
        model.addAttribute("donsARecevoir", ficheDonRepository.countByStatut(StatutDon.DEPOSE));
        model.addAttribute("donsAControler", ficheDonRepository.countByStatut(StatutDon.EN_CONTROLE));
        return "admin/accueil";
    }

    @PostMapping("/admin/alertes/seuil")
    public String modifierSeuil(@RequestParam(required = false) String seuil, RedirectAttributes redirect) {
        Integer valeur = Saisie.entier(seuil);
        try {
            if (valeur == null) {
                throw new IllegalArgumentException("Le seuil doit être un nombre entier.");
            }
            administrationService.modifierSeuilAlerte(valeur);
            redirect.addFlashAttribute("messageSucces", "Seuil d'alerte réglé à " + valeur + " exemplaires.");
        } catch (IllegalArgumentException | CatalogueRequeteException e) {
            redirect.addFlashAttribute("messageErreur", e.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/alertes/{idNotification}/lue")
    public String marquerLue(@PathVariable Long idNotification, RedirectAttributes redirect) {
        try {
            catalogueClient.marquerAlerteLue(idNotification);
        } catch (CatalogueRequeteException e) {
            redirect.addFlashAttribute("messageErreur", e.getMessage());
        }
        return "redirect:/admin";
    }
}
