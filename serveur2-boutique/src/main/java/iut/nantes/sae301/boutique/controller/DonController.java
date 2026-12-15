package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.entity.EtatDon;
import iut.nantes.sae301.boutique.entity.FicheDon;
import iut.nantes.sae301.boutique.formulaire.DonFormulaire;
import iut.nantes.sae301.boutique.regles.ReglesFidelite;
import iut.nantes.sae301.boutique.service.PhotoInvalideException;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Dons de jeux d'occasion, côté client (diagramme d'activités "don") :
 * dépôt de la fiche (avec photos), récapitulatif avec l'étiquette de suivi à coller sur le colis,
 * puis suivi du statut dans la liste des dons.
 */
@Controller
public class DonController {

    @Autowired
    private ServiceDon serviceDon;

    @Autowired
    private StockagePhotosService stockagePhotosService;

    @GetMapping("/dons")
    public String mesDons(HttpSession session, Model model) {
        model.addAttribute("dons", serviceDon.donsDuClient(SessionUtilisateur.idUtilisateur(session)));
        return "dons";
    }

    @GetMapping("/dons/nouveau")
    public String formulaire(Model model) {
        model.addAttribute("formulaire", new DonFormulaire());
        preparerFormulaire(model, new LinkedHashMap<>());
        return "don-formulaire";
    }

    /**
     * HORS COURS : envoi de fichiers (multipart/form-data). Spring range chaque fichier choisi
     * dans un MultipartFile ; StockagePhotosService vérifie la taille, le type et le contenu
     * avant de les enregistrer sous un nom aléatoire (UUID).
     */
    @PostMapping("/dons")
    public String deposer(@ModelAttribute("formulaire") DonFormulaire formulaire,
                          @RequestParam(name = "photos", required = false) List<MultipartFile> photos,
                          HttpSession session, Model model, RedirectAttributes redirect) {
        Map<String, String> erreurs = formulaire.valider();
        List<String> noms = List.of();
        if (erreurs.isEmpty()) {
            try {
                noms = stockagePhotosService.enregistrer(photos);
            } catch (PhotoInvalideException e) {
                erreurs.put("photos", e.getMessage());
            }
        } else if (photos != null && photos.stream().anyMatch(p -> !p.isEmpty())) {
            erreurs.put("photos", "Pour votre sécurité, les photos doivent être choisies à nouveau.");
        }
        if (!erreurs.isEmpty()) {
            preparerFormulaire(model, erreurs);
            return "don-formulaire";
        }
        FicheDon fiche = serviceDon.deposer(SessionUtilisateur.idUtilisateur(session), formulaire, noms);
        redirect.addFlashAttribute("messageSucces", "Votre fiche de don est enregistrée. Imprimez l'étiquette ci-dessous.");
        return "redirect:/dons/" + fiche.getIdDon();
    }

    @GetMapping("/dons/{idDon}")
    public String recapitulatif(@PathVariable Long idDon, HttpSession session, Model model, RedirectAttributes redirect) {
        Optional<FicheDon> fiche = serviceDon.donDuClient(idDon, SessionUtilisateur.idUtilisateur(session));
        if (fiche.isEmpty()) {
            redirect.addFlashAttribute("messageErreur", "Cette fiche de don n'existe pas dans votre espace.");
            return "redirect:/dons";
        }
        model.addAttribute("don", fiche.get());
        return "don-recapitulatif";
    }

    /** Photo d'une fiche : seulement pour son propriétaire, et seulement les noms enregistrés sur la fiche. */
    @GetMapping("/dons/{idDon}/photos/{nom}")
    public ResponseEntity<Resource> photo(@PathVariable Long idDon, @PathVariable String nom, HttpSession session) {
        Optional<FicheDon> fiche = serviceDon.donDuClient(idDon, SessionUtilisateur.idUtilisateur(session));
        if (fiche.isEmpty() || !fiche.get().getNomsImages().contains(nom)) {
            return ResponseEntity.notFound().build();
        }
        Optional<Path> fichier = stockagePhotosService.chemin(nom);
        return fichier.map(PhotoReponse::envoyer).orElseGet(() -> ResponseEntity.notFound().build());
    }

    private void preparerFormulaire(Model model, Map<String, String> erreurs) {
        model.addAttribute("erreurs", erreurs);
        model.addAttribute("etats", EtatDon.values());
        model.addAttribute("maxPhotos", StockagePhotosService.NOMBRE_MAX);
        model.addAttribute("pointsIncomplet", ReglesFidelite.POINTS_DON_INCOMPLET);
        model.addAttribute("tauxComplet", (int) Math.round(ReglesFidelite.TAUX_DON_COMPLET * 100));
        model.addAttribute("pointsParEuro", ReglesFidelite.POINTS_PAR_EURO);
    }
}
