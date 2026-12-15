package iut.nantes.sae301.commun;

/** Une ligne de demande de réservation : quel jeu, combien d'exemplaires. */
public record LigneReservationDto(Long idJeu, Integer quantite) {
}
