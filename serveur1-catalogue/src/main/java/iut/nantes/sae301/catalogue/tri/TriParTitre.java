package iut.nantes.sae301.catalogue.tri;

import iut.nantes.sae301.catalogue.entity.Jeu;

import java.text.Collator;
import java.util.Locale;

/**
 * PATTERN : Strategy. Rôle : STRATÉGIE CONCRÈTE.
 * Trie par titre dans l'ordre alphabétique français (les accents sont bien placés : "Échecs" avec les E).
 */
public class TriParTitre implements CritereTri {

    private final Collator collator = Collator.getInstance(Locale.FRENCH);

    @Override
    public int comparer(Jeu j1, Jeu j2) {
        return collator.compare(j1.getTitre(), j2.getTitre());
    }
}
