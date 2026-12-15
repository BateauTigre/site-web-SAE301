package iut.nantes.sae301.catalogue.filtre;

import iut.nantes.sae301.catalogue.entity.Jeu;

/**
 * PATTERN : Composite. Rôle : FEUILLE (critère simple).
 * Filtre par seuil d'âge : on choisit l'âge du plus jeune joueur (petite enfance, 3, 6, 12, 16, 18 ans)
 * et on garde les jeux dont l'âge minimum est inférieur ou égal à ce seuil.
 * Exemple : "6 ans" garde les jeux 3+ et 6+, mais pas les jeux 12+.
 * (Interprétation de "filtre par seuil minimum" à confirmer par l'équipe : voir README.)
 */
public class CritereAge implements CritereFiltre {

    /** Valeur utilisée pour "Petite enfance" (jeux pour les moins de 3 ans). */
    public static final int PETITE_ENFANCE = 2;

    private final int ageDuJoueur;

    public CritereAge(int ageDuJoueur) {
        this.ageDuJoueur = ageDuJoueur;
    }

    @Override
    public boolean accepte(Jeu jeu) {
        return jeu.getAgeMinimum() <= ageDuJoueur;
    }
}
