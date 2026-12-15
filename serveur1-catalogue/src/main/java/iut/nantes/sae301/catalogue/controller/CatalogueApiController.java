package iut.nantes.sae301.catalogue.controller;

import iut.nantes.sae301.catalogue.filtre.CritereEt;
import iut.nantes.sae301.catalogue.filtre.CriteresRecherche;
import iut.nantes.sae301.catalogue.service.AlerteService;
import iut.nantes.sae301.catalogue.service.CatalogueService;
import iut.nantes.sae301.catalogue.service.StockService;
import iut.nantes.sae301.catalogue.tri.CritereTri;
import iut.nantes.sae301.commun.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST du serveur 1, appelée uniquement par le serveur 2.
 *
 * HORS COURS : @RestController (vu au semestre suivant). C'est un @Controller dont chaque méthode
 * renvoie directement des données, que Spring convertit en JSON, au lieu du nom d'une JSP.
 * @RequestBody fait l'inverse : il transforme le JSON reçu en objet Java.
 *
 * Toutes les adresses commencent par /api et exigent l'en-tête X-Cle-Api (voir CleApiInterceptor).
 */
@RestController
@RequestMapping("/api")
public class CatalogueApiController {

    @Autowired
    private CatalogueService catalogueService;

    @Autowired
    private StockService stockService;

    @Autowired
    private AlerteService alerteService;

    // ------------------------------------------------------------ catalogue

    /** Recherche multicritère : GET /api/jeux?age=6&joueursMin=2&etat=NEUF&tri=prix ... */
    @GetMapping("/jeux")
    public CatalogueReponse rechercher(@RequestParam(required = false) String age,
                                       @RequestParam(required = false) String joueursMin,
                                       @RequestParam(required = false) String joueursMax,
                                       @RequestParam(required = false) String theme,
                                       @RequestParam(required = false) List<String> etat,
                                       @RequestParam(required = false) String format,
                                       @RequestParam(required = false) String prixMin,
                                       @RequestParam(required = false) String prixMax,
                                       @RequestParam(required = false) String tri) {
        CritereEt filtre = CriteresRecherche.construireFiltre(age, joueursMin, joueursMax, theme, etat,
                format, prixMin, prixMax);
        CritereTri critereTri = CriteresRecherche.construireTri(tri);
        return catalogueService.rechercher(filtre, critereTri);
    }

    @GetMapping("/jeux/{idJeu}")
    public JeuDto fiche(@PathVariable Long idJeu) {
        return catalogueService.getJeu(idJeu);
    }

    @GetMapping("/referentiel")
    public ReferentielDto referentiel() {
        return catalogueService.referentiel();
    }

    // ------------------------------------------------------------ administration des jeux

    @PostMapping("/jeux")
    @ResponseStatus(HttpStatus.CREATED)
    public JeuDto creer(@RequestBody JeuFormulaireDto formulaire) {
        return catalogueService.creer(formulaire);
    }

    @PutMapping("/jeux/{idJeu}")
    public JeuDto modifier(@PathVariable Long idJeu, @RequestBody JeuFormulaireDto formulaire) {
        return catalogueService.modifier(idJeu, formulaire);
    }

    @DeleteMapping("/jeux/{idJeu}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long idJeu) {
        catalogueService.supprimer(idJeu);
    }

    @PostMapping("/jeux/{idJeu}/reapprovisionnement")
    public JeuDto reapprovisionner(@PathVariable Long idJeu, @RequestBody QuantiteDto quantite) {
        return catalogueService.reapprovisionner(idJeu, quantite.quantite());
    }

    @PostMapping("/jeux/{idJeu}/prix")
    public JeuDto modifierPrix(@PathVariable Long idJeu, @RequestBody PrixDto prix) {
        return catalogueService.modifierPrix(idJeu, prix.prix());
    }

    // ------------------------------------------------------------ stock

    /**
     * Réservation atomique. 200 + lignes réservées si tout est disponible,
     * sinon 409 (Conflict) + stocks disponibles (voir GestionErreursApi).
     */
    @PostMapping("/stock/reservations")
    public ReservationReponse reserver(@RequestBody ReservationDemande demande) {
        List<LigneReserveeDto> lignes = stockService.reserver(demande.lignes());
        return new ReservationReponse(true, "Stock réservé.", lignes, null);
    }

    /** Remise en stock (commande annulée). */
    @PostMapping("/stock/liberations")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void liberer(@RequestBody ReservationDemande demande) {
        stockService.liberer(demande.lignes());
    }

    // ------------------------------------------------------------ alertes de stock critique

    @GetMapping("/alertes")
    public AlertesDto alertes() {
        return alerteService.alertes();
    }

    @PostMapping("/alertes/seuil")
    public AlertesDto modifierSeuil(@RequestBody SeuilDto seuil) {
        alerteService.modifierSeuil(seuil.seuil());
        return alerteService.alertes();
    }

    @PostMapping("/alertes/{id}/lue")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void marquerLue(@PathVariable Long id) {
        alerteService.marquerLue(id);
    }
}
