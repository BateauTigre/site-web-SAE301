package iut.nantes.sae301.catalogue.tri;

import iut.nantes.sae301.catalogue.entity.Jeu;

/**
 * PATTERN : Strategy. Rôle : STRATÉGIE CONCRÈTE.
 * Trie du jeu le plus récent au plus ancien (décision de l'entrevue).
 * Un jeu sans date de parution est placé à la fin.
 */
public class TriParDateParution implements CritereTri {

    @Override
    public int comparer(Jeu j1, Jeu j2) {
        if (j1.getDateParution() == null && j2.getDateParution() == null) {
            return 0;
        }
        if (j1.getDateParution() == null) {
            return 1;
        }
        if (j2.getDateParution() == null) {
            return -1;
        }
        return j2.getDateParution().compareTo(j1.getDateParution());
    }
}
