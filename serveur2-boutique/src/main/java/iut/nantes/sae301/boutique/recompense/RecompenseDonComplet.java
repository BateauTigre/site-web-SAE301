package iut.nantes.sae301.boutique.recompense;

import iut.nantes.sae301.boutique.entity.FicheDon;
import iut.nantes.sae301.boutique.regles.ReglesFidelite;

/**
 * PATTERN : Strategy. Rôle : STRATÉGIE CONCRÈTE "barème standard".
 * Jeu complet et conforme : 50 % du prix validé, converti en points au même taux qu'un achat
 * (10 points par euro). Exemple : prix validé 20 € -> 10 € -> 100 points.
 */
public class RecompenseDonComplet implements StrategieRecompense {

    @Override
    public int calculerPoints(FicheDon fiche, double prixValide) {
        if (prixValide <= 0) {
            throw new IllegalArgumentException("Le prix validé doit être strictement positif pour un don complet.");
        }
        return (int) Math.round(prixValide * ReglesFidelite.TAUX_DON_COMPLET * ReglesFidelite.POINTS_PAR_EURO);
    }
}
