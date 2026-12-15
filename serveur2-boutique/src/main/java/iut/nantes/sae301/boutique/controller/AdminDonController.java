package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.entity.FicheDon;
import iut.nantes.sae301.boutique.formulaire.Saisie;
import iut.nantes.sae301.boutique.service.ServiceDon;
import iut.nantes.sae301.boutique.service.StockagePhotosService;
import iut.nantes.sae301.boutique.session.SessionUtilisateur;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/**
 * Contrôle des dons par l'administrateur (étapes 3 et 4 du circuit) :
 * réception du colis, puis validation (points calculés par la stratégie) ou refus.
 */
@Controller
public class AdminDonController {

    @Autowired
    private ServiceDon serviceDon;

    @Autowired
    private StockagePhotosService stockagePhotosService;

    @GetMapping("/admin/dons")
    public String liste(Model model) {
        model.addAttribute("dons", serviceDon.tousLesDons());
        return "admin/dons";
    }

    @PostMapping("/admin/dons/{idDon}/reception")
    public String receptionner(@PathVariable Long idDon, HttpSession session, RedirectAttributes redirect) {
        String erreur = serviceDon.receptionner(idDon, SessionUtilisateur.idUtilisateur(session));
        message(redirect, erreur, "Colis réceptionné : le don est en cours de contrôle.");
        return "redirect:/admin/dons#don-" + idDon;
    }

    @PostMapping("/admin/dons/{idDon}/validation")
    public String valider(@PathVariable Long idDon, @RequestParam(required = false) String complet,
                          @RequestParam(required = false) String prixValide, HttpSession session,
                          RedirectAttributes redirect) {
        boolean estComplet = "oui".equals(complet);
        Double prix = Saisie.decimal(prixValide);
        if (estComplet && prix == null) {
            redirect.addFlashAttribute("messageErreur", "Saisissez le prix validé du jeu complet (exemple : 25,00).");
            return "redirect:/admin/dons#don-" + idDon;
        }
        String erreur = serviceDon.valider(idDon, SessionUtilisateur.idUtilisateur(session), estComplet, prix);
        if (erreur == null) {
            Optional<FicheDon> fiche = serviceDon.don(idDon);
            redirect.addFlashAttribute("messageSucces", "Don validé : "
                    + fiche.map(FicheDon::getContrepartie).orElse(0) + " points crédités au client.");
        } else {
            redirect.addFlashAttribute("messageErreur", erreur);
        }
        return "redirect:/admin/dons#don-" + idDon;
    }

    @PostMapping("/admin/dons/{idDon}/refus")
    public String refuser(@PathVariable Long idDon, HttpSession session, RedirectAttributes redirect) {
        String erreur = serviceDon.refuser(idDon, SessionUtilisateur.idUtilisateur(session));
        message(redirect, erreur, "Don refusé : aucune contrepartie n'est versée.");
        return "redirect:/admin/dons#don-" + idDon;
    }

    @GetMapping("/admin/dons/{idDon}/photos/{nom}")
    public ResponseEntity<Resource> photo(@PathVariable Long idDon, @PathVariable String nom) {
        Optional<FicheDon> fiche = serviceDon.don(idDon);
        if (fiche.isEmpty() || !fiche.get().getNomsImages().contains(nom)) {
            return ResponseEntity.notFound().build();
        }
        return stockagePhotosService.chemin(nom).map(PhotoReponse::envoyer)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private void message(RedirectAttributes redirect, String erreur, String succes) {
        if (erreur == null) {
            redirect.addFlashAttribute("messageSucces", succes);
        } else {
            redirect.addFlashAttribute("messageErreur", erreur);
        }
    }
}
