package iut.nantes.sae301.commun;

import java.util.List;

/**
 * Réponse du serveur 1 à une recherche dans le catalogue.
 * Elle contient les jeux trouvés ET les listes utiles aux filtres (thèmes, formats),
 * pour que la page catalogue n'ait besoin que d'un seul appel au serveur 1 (performance).
 */
public record CatalogueReponse(List<JeuDto> jeux, List<String> categories, List<String> formats) {
}
