package iut.nantes.sae301.catalogue.filtre;

import iut.nantes.sae301.catalogue.entity.Jeu;

/**
 * PATTERN : Composite. Rôle : FEUILLE.
 * Double curseur "nombre de joueurs" : on garde les jeux jouables avec au moins un nombre
 * de joueurs compris entre min et max (les deux intervalles se chevauchent).
 * Exemple : min = 2, max = 2 garde les jeux à 2 joueurs et les jeux "2 à 6 joueurs".
 */
public class CritereNbJoueurs implements CritereFiltre {

    private final int min;
    private final int max;

    public CritereNbJoueurs(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("Le nombre minimum de joueurs dépasse le maximum");
        }
        this.min = min;
        this.max = max;
    }

    @Override
    public boolean accepte(Jeu jeu) {
        return jeu.getNbJoueursMin() <= max && jeu.getNbJoueursMax() >= min;
    }
}
