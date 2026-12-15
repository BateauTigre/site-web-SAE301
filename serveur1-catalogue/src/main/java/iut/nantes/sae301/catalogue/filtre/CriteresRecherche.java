package iut.nantes.sae301.catalogue.filtre;

import iut.nantes.sae301.catalogue.entity.EtatJeu;
import iut.nantes.sae301.catalogue.entity.FormatJeu;
import iut.nantes.sae301.catalogue.exception.CritereInvalideException;
import iut.nantes.sae301.catalogue.tri.CritereTri;
import iut.nantes.sae301.catalogue.tri.TriParDateParution;
import iut.nantes.sae301.catalogue.tri.TriParPrix;
import iut.nantes.sae301.catalogue.tri.TriParTitre;

import java.util.List;
import java.util.Set;

/**
 * Transforme les paramètres de recherche reçus (du texte) en objets des patterns :
 * un CritereEt (Composite) contenant les feuilles choisies et une stratégie de tri (Strategy).
 *
 * Diagramme d'activités "Filtrage du catalogue" : le site vérifie la validité des critères
 * et renvoie un message d'erreur s'ils sont incohérents (CritereInvalideException).
 */
public final class CriteresRecherche {

    /** Seuils d'âge proposés par le dossier : petite enfance, 3+, 6+, 12+, 16+, 18+. */
    public static final Set<Integer> AGES_AUTORISES = Set.of(CritereAge.PETITE_ENFANCE, 3, 6, 12, 16, 18);

    public static final int JOUEURS_MAX_CURSEUR = 20;

    private CriteresRecherche() {
    }

    /**
     * Construit le filtre composite. Chaque paramètre vide est simplement ignoré.
     */
    public static CritereEt construireFiltre(String age, String joueursMin, String joueursMax, String theme,
                                             List<String> etats, String format, String prixMin, String prixMax) {
        CritereEt filtre = new CritereEt();

        if (estRempli(age)) {
            int valeur = entier(age, "L'âge");
            if (!AGES_AUTORISES.contains(valeur)) {
                throw new CritereInvalideException("Tranche d'âge inconnue.");
            }
            filtre.ajouter(new CritereAge(valeur));
        }

        if (estRempli(joueursMin) || estRempli(joueursMax)) {
            int min = estRempli(joueursMin) ? entier(joueursMin, "Le nombre minimum de joueurs") : 1;
            int max = estRempli(joueursMax) ? entier(joueursMax, "Le nombre maximum de joueurs") : JOUEURS_MAX_CURSEUR;
            if (min < 1 || max < 1) {
                throw new CritereInvalideException("Le nombre de joueurs doit être au moins 1.");
            }
            if (min > max) {
                throw new CritereInvalideException("Le nombre minimum de joueurs dépasse le maximum.");
            }
            filtre.ajouter(new CritereNbJoueurs(min, max));
        }

        if (estRempli(theme)) {
            filtre.ajouter(new CritereThematique(theme.trim()));
        }

        // Neuf / Occasion : une seule case cochée = on filtre ; les deux ou aucune = pas de filtre.
        if (etats != null) {
            List<String> etatsRemplis = etats.stream().filter(CriteresRecherche::estRempli).distinct().toList();
            for (String etat : etatsRemplis) {
                lireEtat(etat); // vérifie que la valeur est connue
            }
            if (etatsRemplis.size() == 1) {
                filtre.ajouter(new CritereEtat(lireEtat(etatsRemplis.get(0))));
            }
        }

        if (estRempli(format)) {
            try {
                filtre.ajouter(new CritereFormat(FormatJeu.valueOf(format.trim())));
            } catch (IllegalArgumentException e) {
                throw new CritereInvalideException("Format de jeu inconnu.");
            }
        }

        if (estRempli(prixMin) || estRempli(prixMax)) {
            double min = estRempli(prixMin) ? decimal(prixMin, "Le prix minimum") : 0;
            double max = estRempli(prixMax) ? decimal(prixMax, "Le prix maximum") : Double.MAX_VALUE;
            if (min < 0 || max < 0) {
                throw new CritereInvalideException("Un prix ne peut pas être négatif.");
            }
            if (min > max) {
                throw new CritereInvalideException("Le prix minimum dépasse le prix maximum.");
            }
            filtre.ajouter(new CriterePrix(min, max));
        }
        return filtre;
    }

    /**
     * Choisit la stratégie de tri. Par défaut : du plus récent au plus ancien.
     */
    public static CritereTri construireTri(String tri) {
        if (!estRempli(tri)) {
            return new TriParDateParution();
        }
        return switch (tri.trim()) {
            case "prix" -> new TriParPrix(true);
            case "prix-desc" -> new TriParPrix(false);
            case "titre" -> new TriParTitre();
            case "date" -> new TriParDateParution();
            default -> throw new CritereInvalideException("Ordre de tri inconnu.");
        };
    }

    private static EtatJeu lireEtat(String etat) {
        try {
            return EtatJeu.valueOf(etat.trim());
        } catch (IllegalArgumentException e) {
            throw new CritereInvalideException("État de jeu inconnu (Neuf ou Occasion).");
        }
    }

    private static boolean estRempli(String valeur) {
        return valeur != null && !valeur.isBlank();
    }

    private static int entier(String valeur, String nom) {
        try {
            return Integer.parseInt(valeur.trim());
        } catch (NumberFormatException e) {
            throw new CritereInvalideException(nom + " doit être un nombre entier.");
        }
    }

    private static double decimal(String valeur, String nom) {
        try {
            return Double.parseDouble(valeur.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new CritereInvalideException(nom + " doit être un nombre.");
        }
    }
}
