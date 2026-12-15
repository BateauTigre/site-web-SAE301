package iut.nantes.sae301.commun;

/**
 * Une ligne réservée avec succès. Le titre et le prix viennent du serveur 1 au moment
 * de la réservation : ce sont eux qui seront figés dans la commande (LigneCommande).
 */
public record LigneReserveeDto(Long idJeu, String titre, Double prixUnitaire, Integer quantite, Integer stockRestant) {
}
