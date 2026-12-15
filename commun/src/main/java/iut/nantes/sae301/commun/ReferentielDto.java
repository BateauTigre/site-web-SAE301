package iut.nantes.sae301.commun;

import java.util.List;

/**
 * Listes de référence pour le formulaire d'ajout ou de modification d'un jeu (administration) :
 * catégories, sociétés, formats et jeux pouvant servir de jeu de base pour une extension.
 */
public record ReferentielDto(List<String> categories, List<SocieteDto> societes,
                             List<String> formats, List<JeuResumeDto> jeux) {
}
