package iut.nantes.sae301.boutique.recompense;

import iut.nantes.sae301.boutique.entity.FicheDon;
import iut.nantes.sae301.boutique.regles.ReglesFidelite;

/**
 * PATTERN : Strategy. Rôle : STRATÉGIE CONCRÈTE "forfait".
 * Jeu incomplet mais valorisable : montant fixe de 50 points, quel que soit le prix.
 */
public class RecompenseDonIncomplet implements StrategieRecompense {

    @Override
    public int calculerPoints(FicheDon fiche, double prixValide) {
        return ReglesFidelite.POINTS_DON_INCOMPLET;
    }
}
