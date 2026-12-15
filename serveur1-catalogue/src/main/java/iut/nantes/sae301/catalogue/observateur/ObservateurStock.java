package iut.nantes.sae301.catalogue.observateur;

import iut.nantes.sae301.catalogue.entity.Jeu;

/**
 * PATTERN : Observer. Rôle : interface OBSERVATEUR.
 * Tout objet qui veut être prévenu d'un changement de stock d'un Jeu implémente cette interface.
 * Le sujet (Jeu) appelle mettreAJour(this) dans sa méthode notifier().
 */
public interface ObservateurStock {

    void mettreAJour(Jeu jeu);
}
