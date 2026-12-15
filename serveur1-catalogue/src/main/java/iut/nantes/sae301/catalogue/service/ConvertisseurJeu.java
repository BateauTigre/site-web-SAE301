package iut.nantes.sae301.catalogue.service;

import iut.nantes.sae301.catalogue.entity.Categorie;
import iut.nantes.sae301.catalogue.entity.Distinction;
import iut.nantes.sae301.catalogue.entity.Jeu;
import iut.nantes.sae301.commun.JeuDto;
import iut.nantes.sae301.commun.JeuResumeDto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Transforme une entité Jeu (base de données) en JeuDto (JSON envoyé au serveur 2).
 * On n'envoie jamais directement les entités : on choisit ce qui sort, et on évite les boucles
 * jeu -> extension -> jeu de base -> extension...
 */
public final class ConvertisseurJeu {

    private ConvertisseurJeu() {
    }

    /**
     * @param avecExtensions true pour la fiche détaillée (liste des extensions), false pour une liste
     */
    public static JeuDto versDto(Jeu jeu, boolean avecExtensions) {
        List<String> categories = new ArrayList<>();
        for (Categorie categorie : jeu.getCategories()) {
            categories.add(categorie.getLibelle());
        }
        categories.sort(Comparator.naturalOrder());

        List<String> distinctions = new ArrayList<>();
        for (Distinction distinction : jeu.getDistinctions()) {
            distinctions.add(distinction.getLibelle());
        }
        distinctions.sort(Comparator.naturalOrder());

        List<JeuResumeDto> extensions = new ArrayList<>();
        if (avecExtensions) {
            for (Jeu extension : jeu.getExtensions()) {
                extensions.add(versResume(extension));
            }
        }

        return new JeuDto(
                jeu.getIdJeu(),
                jeu.getTitre(),
                jeu.getDescription(),
                jeu.getPrix(),
                jeu.getEtat().name(),
                jeu.getFormat().name(),
                jeu.getAgeMinimum(),
                jeu.getNbJoueursMin(),
                jeu.getNbJoueursMax(),
                jeu.getDureePartie(),
                jeu.getNomImage(),
                jeu.getQuantiteStock(),
                jeu.getDateParution(),
                jeu.getSociete() == null ? null : jeu.getSociete().getIdSociete(),
                jeu.getSociete() == null ? null : jeu.getSociete().getNom(),
                categories,
                distinctions,
                jeu.getJeuDeBase() == null ? null : versResume(jeu.getJeuDeBase()),
                extensions);
    }

    public static JeuResumeDto versResume(Jeu jeu) {
        return new JeuResumeDto(jeu.getIdJeu(), jeu.getTitre(), jeu.getEtat().name());
    }
}
