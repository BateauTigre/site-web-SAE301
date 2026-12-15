package iut.nantes.sae301.catalogue.service;

import iut.nantes.sae301.catalogue.entity.Jeu;
import iut.nantes.sae301.catalogue.exception.JeuIntrouvableException;
import iut.nantes.sae301.catalogue.exception.StockInsuffisantException;
import iut.nantes.sae301.catalogue.observateur.AlerteStockCritique;
import iut.nantes.sae301.catalogue.repository.JeuRepository;
import iut.nantes.sae301.commun.LigneReservationDto;
import iut.nantes.sae301.commun.LigneReserveeDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Réservation atomique du stock (besoin FE : pas de survente en accès concurrents).
 *
 * Déroulement d'une réservation (une seule transaction) :
 *  1. pour chaque jeu, SELECT ... FOR UPDATE : la ligne est verrouillée ;
 *  2. on vérifie que TOUS les jeux ont assez d'exemplaires ;
 *  3. s'il en manque : exception -> ROLLBACK, rien n'est réservé, les verrous sont libérés ;
 *  4. sinon : Jeu.reserver() décrémente chaque stock (et prévient l'observateur d'alerte) -> COMMIT.
 *
 * Les jeux sont verrouillés dans l'ordre croissant de leur identifiant : deux paniers qui
 * contiennent les mêmes jeux les verrouillent dans le même ordre, ce qui évite un interblocage
 * (chacun attendrait le verrou de l'autre).
 */
@Service
public class StockService {

    @Autowired
    private JeuRepository jeuRepository;

    @Autowired
    private AlerteStockCritique alerteStockCritique;

    @Transactional
    public List<LigneReserveeDto> reserver(List<LigneReservationDto> lignes) {
        Map<Long, Integer> quantites = regrouper(lignes);

        // 1 et 2 : verrouiller puis vérifier
        Map<Long, Jeu> jeux = new LinkedHashMap<>();
        Map<Long, Integer> manquants = new LinkedHashMap<>();
        for (Map.Entry<Long, Integer> entree : quantites.entrySet()) {
            Long idJeu = entree.getKey();
            Jeu jeu = jeuRepository.findByIdPourMiseAJour(idJeu)
                    .orElseThrow(() -> new JeuIntrouvableException(idJeu));
            jeux.put(idJeu, jeu);
            if (jeu.getQuantiteStock() < entree.getValue()) {
                manquants.put(idJeu, jeu.getQuantiteStock());
            }
        }

        // 3 : au moins un jeu en défaut -> ROLLBACK (l'exception fait annuler la transaction)
        if (!manquants.isEmpty()) {
            throw new StockInsuffisantException(manquants);
        }

        // 4 : tout est disponible -> on réserve
        List<LigneReserveeDto> reservees = new ArrayList<>();
        for (Map.Entry<Long, Integer> entree : quantites.entrySet()) {
            Jeu jeu = jeux.get(entree.getKey());
            jeu.ajouterObservateur(alerteStockCritique);
            jeu.reserver(entree.getValue());
            reservees.add(new LigneReserveeDto(jeu.getIdJeu(), jeu.getTitre(), jeu.getPrix(),
                    entree.getValue(), jeu.getQuantiteStock()));
        }
        return reservees;
    }

    /**
     * Remet en stock les exemplaires d'une commande annulée (ou d'une commande qui n'a pas pu
     * être enregistrée par le serveur 2). Un jeu supprimé entre-temps est simplement ignoré.
     */
    @Transactional
    public void liberer(List<LigneReservationDto> lignes) {
        Map<Long, Integer> quantites = regrouper(lignes);
        for (Map.Entry<Long, Integer> entree : quantites.entrySet()) {
            Optional<Jeu> jeu = jeuRepository.findByIdPourMiseAJour(entree.getKey());
            jeu.ifPresent(j -> j.reapprovisionner(entree.getValue()));
        }
    }

    /**
     * Vérifie les lignes et additionne les quantités d'un même jeu.
     * TreeMap : les clés (identifiants) sont triées par ordre croissant.
     */
    private Map<Long, Integer> regrouper(List<LigneReservationDto> lignes) {
        if (lignes == null || lignes.isEmpty()) {
            throw new IllegalArgumentException("La demande ne contient aucune ligne.");
        }
        Map<Long, Integer> quantites = new TreeMap<>();
        for (LigneReservationDto ligne : lignes) {
            if (ligne == null || ligne.idJeu() == null || ligne.quantite() == null || ligne.quantite() <= 0) {
                throw new IllegalArgumentException("Ligne de réservation invalide.");
            }
            quantites.merge(ligne.idJeu(), ligne.quantite(), Integer::sum);
        }
        return quantites;
    }
}
