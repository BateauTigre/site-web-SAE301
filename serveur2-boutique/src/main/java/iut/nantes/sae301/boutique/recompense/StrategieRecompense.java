package iut.nantes.sae301.boutique.recompense;

import iut.nantes.sae301.boutique.entity.FicheDon;

/**
 * PATTERN : Strategy. Rôle : interface STRATÉGIE.
 * Pourquoi ici : la contrepartie d'un don se calcule différemment selon que le jeu est complet
 * (barème proportionnel au prix) ou incomplet (forfait). Chaque règle est une classe séparée ;
 * ServiceDon l'utilise sans savoir laquelle il a reçue. Ajouter une règle = ajouter une classe.
 */
public interface StrategieRecompense {

    /** @return le nombre de points de fidélité à créditer au donateur */
    int calculerPoints(FicheDon fiche, double prixValide);
}
