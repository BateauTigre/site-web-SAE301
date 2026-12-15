package iut.nantes.sae301.commun;

import java.util.List;

/**
 * Demande de réservation (ou de libération) de stock envoyée par le serveur 2 au serveur 1.
 * Toutes les lignes sont traitées dans UNE seule transaction : soit tout est réservé, soit rien.
 */
public record ReservationDemande(List<LigneReservationDto> lignes) {
}
