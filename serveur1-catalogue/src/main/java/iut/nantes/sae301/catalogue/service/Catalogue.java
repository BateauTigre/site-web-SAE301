package iut.nantes.sae301.catalogue.service;

import iut.nantes.sae301.catalogue.entity.Jeu;
import iut.nantes.sae301.catalogue.filtre.CritereFiltre;
import iut.nantes.sae301.catalogue.tri.CritereTri;

import java.util.ArrayList;
import java.util.List;

/**
 * Le catalogue (diagramme de conception : Catalogue.filtrerEtTrier(filtre, tri)).
 *
 * PATTERN : Strategy. Rôle : CONTEXTE. Il utilise une stratégie de tri (CritereTri) sans la connaître.
 * Il utilise aussi un filtre Composite (CritereFiltre) : une feuille ou un CritereEt, peu importe.
 */
public class Catalogue {

    private final List<Jeu> jeux;

    public Catalogue(List<Jeu> jeux) {
        this.jeux = jeux;
    }

    /**
     * @param filtre critère à respecter (null = aucun filtre)
     * @param tri    ordre d'affichage (null = ordre d'origine)
     * @return une nouvelle liste : la liste du catalogue n'est pas modifiée
     */
    public List<Jeu> filtrerEtTrier(CritereFiltre filtre, CritereTri tri) {
        List<Jeu> resultat = new ArrayList<>();
        for (Jeu jeu : jeux) {
            if (filtre == null || filtre.accepte(jeu)) {
                resultat.add(jeu);
            }
        }
        if (tri != null) {
            // tri::comparer transforme notre stratégie en Comparator Java
            resultat.sort(tri::comparer);
        }
        return resultat;
    }

    public List<Jeu> getJeux() {
        return jeux;
    }
}
