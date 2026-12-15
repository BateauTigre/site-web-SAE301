package iut.nantes.sae301.boutique.regles;

/**
 * Toutes les valeurs chiffrées du programme de fidélité et des dons, réunies à UN seul endroit
 * pour pouvoir les changer facilement quand l'équipe les aura confirmées.
 *
 * Version finale du dossier : 10 points par euro dépensé (commandes payées) ;
 * 2000 points = 10 € de réduction ; 5000 points = 40 € ; points dépensés supprimés ;
 * pas de péremption, pas de transfert.
 * Dons : complet et conforme = 50 % du prix validé, converti en points au même taux qu'un achat
 * (à confirmer) ; incomplet mais valorisable = 50 points ; refus = rien.
 */
public final class ReglesFidelite {

    /** Points gagnés par euro payé. */
    public static final int POINTS_PAR_EURO = 10;

    /** Premier palier : 2000 points donnent 10 € de réduction. */
    public static final int PALIER_1_POINTS = 2000;
    public static final double PALIER_1_REDUCTION = 10.0;

    /** Second palier : 5000 points donnent 40 € de réduction. */
    public static final int PALIER_2_POINTS = 5000;
    public static final double PALIER_2_REDUCTION = 40.0;

    /** Don complet : part du prix validé rendue au client (50 %). */
    public static final double TAUX_DON_COMPLET = 0.5;

    /** Don incomplet mais valorisable : forfait de points. */
    public static final int POINTS_DON_INCOMPLET = 50;

    private ReglesFidelite() {
    }

    /**
     * Réduction (en euros) correspondant à un palier de points.
     *
     * @throws IllegalArgumentException si le nombre de points n'est pas un palier
     */
    public static double reductionPourPalier(int points) {
        if (points == PALIER_1_POINTS) {
            return PALIER_1_REDUCTION;
        }
        if (points == PALIER_2_POINTS) {
            return PALIER_2_REDUCTION;
        }
        throw new IllegalArgumentException("Seuls les paliers de " + PALIER_1_POINTS + " et "
                + PALIER_2_POINTS + " points peuvent être utilisés.");
    }

    /** Arrondi au centime (les montants sont des Double, comme dans le diagramme). */
    public static double arrondir(double montant) {
        return Math.round(montant * 100.0) / 100.0;
    }
}
