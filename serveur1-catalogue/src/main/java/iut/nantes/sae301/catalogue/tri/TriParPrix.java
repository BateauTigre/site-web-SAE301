package iut.nantes.sae301.catalogue.tri;

import iut.nantes.sae301.catalogue.entity.Jeu;

/**
 * PATTERN : Strategy. Rôle : STRATÉGIE CONCRÈTE.
 * Trie par prix croissant (ou décroissant si croissant = false).
 */
public class TriParPrix implements CritereTri {

    private final boolean croissant;

    public TriParPrix(boolean croissant) {
        this.croissant = croissant;
    }

    @Override
    public int comparer(Jeu j1, Jeu j2) {
        int resultat = Double.compare(j1.getPrix(), j2.getPrix());
        return croissant ? resultat : -resultat;
    }
}
