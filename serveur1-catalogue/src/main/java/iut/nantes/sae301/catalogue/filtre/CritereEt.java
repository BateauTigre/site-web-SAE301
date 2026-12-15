package iut.nantes.sae301.catalogue.filtre;

import iut.nantes.sae301.catalogue.entity.Jeu;

import java.util.ArrayList;
import java.util.List;

/**
 * PATTERN : Composite. Rôle : NŒUD COMPOSITE.
 * Il contient d'autres critères (feuilles ou autres CritereEt) et accepte un jeu
 * seulement si TOUS ses critères l'acceptent. Il s'arrête au premier critère qui refuse.
 * Un CritereEt vide accepte tous les jeux (aucun filtre choisi).
 */
public class CritereEt implements CritereFiltre {

    private final List<CritereFiltre> criteres = new ArrayList<>();

    public void ajouter(CritereFiltre critere) {
        if (critere != null) {
            criteres.add(critere);
        }
    }

    public void retirer(CritereFiltre critere) {
        criteres.remove(critere);
    }

    public int nombreDeCriteres() {
        return criteres.size();
    }

    @Override
    public boolean accepte(Jeu jeu) {
        for (CritereFiltre critere : criteres) {
            if (!critere.accepte(jeu)) {
                return false; // inutile de tester la suite
            }
        }
        return true;
    }
}
