package iut.nantes.sae301.catalogue;

import iut.nantes.sae301.catalogue.entity.*;

import java.time.LocalDate;

/** Petites fabriques d'objets pour les tests unitaires (sans base de données). */
public final class OutilsTest {

    private OutilsTest() {
    }

    public static Jeu jeu(String titre, double prix, int age, int joueursMin, int joueursMax, int stock) {
        return new Jeu(titre, "description", prix, EtatJeu.NEUF, FormatJeu.CARTES, age, joueursMin, joueursMax, 30,
                "image.svg", stock, LocalDate.of(2020, 1, 1), null);
    }

    public static Jeu jeu(String titre, double prix, EtatJeu etat, FormatJeu format, LocalDate date, String... categories) {
        Jeu jeu = new Jeu(titre, "description", prix, etat, format, 8, 2, 4, 30, "image.svg", 10, date, null);
        for (String libelle : categories) {
            jeu.ajouterCategorie(new Categorie(libelle));
        }
        return jeu;
    }
}
