package iut.nantes.sae301.catalogue.tri;

import iut.nantes.sae301.catalogue.entity.Jeu;

/**
 * PATTERN : Strategy. Rôle : interface STRATÉGIE.
 * Pourquoi ici : l'utilisateur choisit l'ordre d'affichage du catalogue (prix, titre, date de parution).
 * Chaque façon de trier est une classe à part, interchangeable et testable séparément ;
 * Catalogue.filtrerEtTrier reçoit la stratégie choisie sans connaître son contenu.
 */
public interface CritereTri {

    /**
     * @return un nombre négatif si j1 doit être avant j2, positif s'il doit être après, 0 sinon
     */
    int comparer(Jeu j1, Jeu j2);
}
