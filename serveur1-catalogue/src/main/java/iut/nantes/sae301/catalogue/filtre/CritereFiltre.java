package iut.nantes.sae301.catalogue.filtre;

import iut.nantes.sae301.catalogue.entity.Jeu;

/**
 * PATTERN : Composite. Rôle : COMPOSANT (interface commune).
 * Pourquoi ici : filtrage multicritère du catalogue (besoin FN). Un critère simple (une "feuille")
 * et une combinaison de critères (le "nœud" CritereEt) s'utilisent de la même façon :
 * on leur demande seulement si un jeu est accepté. Le catalogue n'a donc pas besoin de savoir
 * combien de filtres l'utilisateur a cochés.
 */
public interface CritereFiltre {

    /** @return true si le jeu respecte ce critère */
    boolean accepte(Jeu jeu);
}
