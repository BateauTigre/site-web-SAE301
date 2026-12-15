package iut.nantes.sae301.catalogue.filtre;

import iut.nantes.sae301.catalogue.entity.Categorie;
import iut.nantes.sae301.catalogue.entity.Jeu;

/**
 * PATTERN : Composite. Rôle : FEUILLE.
 * Garde les jeux qui appartiennent à la thématique demandée (Ambiance, Enquête, Coopératif...).
 */
public class CritereThematique implements CritereFiltre {

    private final String libelle;

    public CritereThematique(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public boolean accepte(Jeu jeu) {
        for (Categorie categorie : jeu.getCategories()) {
            if (categorie.getLibelle().equalsIgnoreCase(libelle)) {
                return true;
            }
        }
        return false;
    }
}
