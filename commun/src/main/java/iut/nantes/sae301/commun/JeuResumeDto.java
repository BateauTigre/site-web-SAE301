package iut.nantes.sae301.commun;

/**
 * Version courte d'un jeu (identifiant, titre, état), utilisée pour les extensions,
 * le jeu de base d'une extension et les listes de choix de l'administration.
 */
public record JeuResumeDto(Long idJeu, String titre, String etat) {
}
