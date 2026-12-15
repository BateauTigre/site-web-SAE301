package iut.nantes.sae301.commun;

import java.util.List;

/**
 * Réponse du serveur 1 à une recherche dans le catalogue.
 * Elle contient les jeux trouvés ET ce qui sert à construire les filtres : listes des thèmes et formats,
 * prix le plus bas / le plus haut et nombre de joueurs minimum / maximum de TOUT le catalogue
 * (bornes des curseurs). Ainsi la page catalogue n'a besoin que d'un seul appel au serveur 1 (performance).
 */
public record CatalogueReponse(List<JeuDto> jeux, List<String> categories, List<String> formats,
                               Double prixMinimum, Double prixMaximum,
                               Integer joueursMinimum, Integer joueursMaximum) {
}
