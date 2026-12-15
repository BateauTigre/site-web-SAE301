package iut.nantes.sae301.catalogue.filtre;

import iut.nantes.sae301.catalogue.entity.EtatJeu;
import iut.nantes.sae301.catalogue.entity.Jeu;

/**
 * PATTERN : Composite. Rôle : FEUILLE.
 * Case à cocher Neuf / Occasion : garde les jeux dans l'état demandé.
 */
public class CritereEtat implements CritereFiltre {

    private final EtatJeu etat;

    public CritereEtat(EtatJeu etat) {
        this.etat = etat;
    }

    @Override
    public boolean accepte(Jeu jeu) {
        return jeu.getEtat() == etat;
    }
}
