package iut.nantes.sae301.commun;

import java.util.List;
import java.util.Map;

/**
 * Réponse du serveur 1 à une demande de réservation.
 *  - reussie = true  : lignes contient les lignes réservées (titre et prix à figer) ;
 *  - reussie = false : message explique le problème et stocksDisponibles donne,
 *    pour chaque jeu en défaut, la quantité encore disponible (pour mettre le panier à jour).
 */
public record ReservationReponse(boolean reussie, String message,
                                 List<LigneReserveeDto> lignes,
                                 Map<Long, Integer> stocksDisponibles) {
}
