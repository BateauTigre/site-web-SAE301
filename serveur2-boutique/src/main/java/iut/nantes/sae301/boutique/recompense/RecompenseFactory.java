package iut.nantes.sae301.boutique.recompense;

import iut.nantes.sae301.boutique.entity.FicheDon;

/**
 * PATTERN : Factory (fabrique). Rôle : choisir et créer la bonne stratégie.
 * Pourquoi ici : la décision "quelle règle de récompense ?" est prise à un seul endroit,
 * d'après la fiche (estComplet). ServiceDon n'a jamais besoin d'écrire "new RecompenseDon...".
 */
public final class RecompenseFactory {

    private RecompenseFactory() {
    }

    public static StrategieRecompense fabrique(FicheDon fiche) {
        if (fiche.isEstComplet()) {
            return new RecompenseDonComplet();
        }
        return new RecompenseDonIncomplet();
    }
}
