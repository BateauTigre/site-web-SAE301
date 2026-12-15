package iut.nantes.sae301.catalogue.filtre;

import iut.nantes.sae301.catalogue.entity.FormatJeu;
import iut.nantes.sae301.catalogue.entity.Jeu;

/**
 * PATTERN : Composite. Rôle : FEUILLE.
 * Garde les jeux d'un format donné (plateau, cartes, dés...).
 */
public class CritereFormat implements CritereFiltre {

    private final FormatJeu format;

    public CritereFormat(FormatJeu format) {
        this.format = format;
    }

    @Override
    public boolean accepte(Jeu jeu) {
        return jeu.getFormat() == format;
    }
}
