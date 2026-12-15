package iut.nantes.sae301.catalogue.filtre;

import iut.nantes.sae301.catalogue.entity.Jeu;

/**
 * PATTERN : Composite. Rôle : FEUILLE.
 * Garde les jeux dont le prix est compris entre prixMin et prixMax (bornes incluses).
 */
public class CriterePrix implements CritereFiltre {

    private final double prixMin;
    private final double prixMax;

    public CriterePrix(double prixMin, double prixMax) {
        if (prixMin < 0 || prixMin > prixMax) {
            throw new IllegalArgumentException("Fourchette de prix invalide");
        }
        this.prixMin = prixMin;
        this.prixMax = prixMax;
    }

    @Override
    public boolean accepte(Jeu jeu) {
        return jeu.getPrix() >= prixMin && jeu.getPrix() <= prixMax;
    }
}
