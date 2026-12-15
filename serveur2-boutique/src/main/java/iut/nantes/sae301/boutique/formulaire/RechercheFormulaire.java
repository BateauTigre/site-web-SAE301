package iut.nantes.sae301.boutique.formulaire;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Critères du formulaire de filtrage du catalogue (paramètres de l'URL /catalogue?...).
 * Tous les champs sont du texte ; valider() vérifie leur cohérence AVANT d'appeler le serveur 1
 * (diagramme d'activités : "le site vérifie la validité des critères").
 */
public class RechercheFormulaire {

    public static final Set<String> AGES = Set.of("2", "3", "6", "12", "16", "18");
    public static final Set<String> TRIS = Set.of("date", "prix", "prix-desc", "titre");
    public static final Set<String> ETATS = Set.of("NEUF", "OCCASION");
    public static final int JOUEURS_MAX = 20;

    private String age;
    private String joueursMin;
    private String joueursMax;
    private String theme;
    private List<String> etat = new ArrayList<>();
    private String format;
    private String prixMin;
    private String prixMax;
    private String tri;

    /** @return un message d'erreur lisible, ou null si tout est correct */
    public String valider() {
        if (!Saisie.estVide(age) && !AGES.contains(age.trim())) {
            return "Choisissez une tranche d'âge de la liste.";
        }
        Integer min = Saisie.entier(joueursMin);
        Integer max = Saisie.entier(joueursMax);
        if ((!Saisie.estVide(joueursMin) && min == null) || (!Saisie.estVide(joueursMax) && max == null)) {
            return "Le nombre de joueurs doit être un nombre entier.";
        }
        if ((min != null && (min < 1 || min > JOUEURS_MAX)) || (max != null && (max < 1 || max > JOUEURS_MAX))) {
            return "Le nombre de joueurs doit être compris entre 1 et " + JOUEURS_MAX + ".";
        }
        if (min != null && max != null && min > max) {
            return "Le nombre minimum de joueurs dépasse le maximum.";
        }
        Double pMin = Saisie.decimal(prixMin);
        Double pMax = Saisie.decimal(prixMax);
        if ((!Saisie.estVide(prixMin) && pMin == null) || (!Saisie.estVide(prixMax) && pMax == null)) {
            return "Le prix doit être un nombre.";
        }
        if ((pMin != null && pMin < 0) || (pMax != null && pMax < 0)) {
            return "Un prix ne peut pas être négatif.";
        }
        if (pMin != null && pMax != null && pMin > pMax) {
            return "Le prix minimum dépasse le prix maximum.";
        }
        if (Saisie.tropLong(theme, 60) || (!Saisie.estVide(format) && !format.trim().matches("[A-Z_]{1,20}"))) {
            return "Thématique ou format inconnu.";
        }
        for (String e : etat) {
            if (!Saisie.estVide(e) && !ETATS.contains(e.trim())) {
                return "État inconnu : choisissez Neuf ou Occasion.";
            }
        }
        if (!Saisie.estVide(tri) && !TRIS.contains(tri.trim())) {
            return "Ordre de tri inconnu.";
        }
        return null;
    }

    /** Vrai si au moins un critère est rempli (pour afficher "Effacer les filtres"). */
    public boolean isFiltreActif() {
        return !Saisie.estVide(age) || !Saisie.estVide(joueursMin) || !Saisie.estVide(joueursMax)
                || !Saisie.estVide(theme) || !etat.isEmpty() || !Saisie.estVide(format)
                || !Saisie.estVide(prixMin) || !Saisie.estVide(prixMax);
    }

    /** Pour cocher les cases dans la JSP : ${recherche.etatCoche('NEUF')}. */
    /**
     * Les champs prix et joueurs sont pré-remplis avec les bornes du catalogue (prix le plus bas, etc.).
     * Une valeur égale à la borne (ou au-delà) ne filtre rien : on la vide, pour que la page ne
     * la compte pas comme un filtre actif (lien « Effacer les filtres »). Le résultat ne change pas.
     */
    public void ignorerBornes(int prixPlancher, int prixPlafond, int joueursPlancher, int joueursPlafond) {
        Double pMin = Saisie.decimal(prixMin);
        if (pMin != null && pMin <= prixPlancher) {
            prixMin = null;
        }
        Double pMax = Saisie.decimal(prixMax);
        if (pMax != null && pMax >= prixPlafond) {
            prixMax = null;
        }
        Integer jMin = Saisie.entier(joueursMin);
        if (jMin != null && jMin <= joueursPlancher) {
            joueursMin = null;
        }
        Integer jMax = Saisie.entier(joueursMax);
        if (jMax != null && jMax >= joueursPlafond) {
            joueursMax = null;
        }
    }

    public boolean etatCoche(String valeur) {
        return etat.contains(valeur);
    }

    // ------------------------------------------------------------------ accesseurs (liaison Spring)

    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getJoueursMin() {
        return joueursMin;
    }

    public void setJoueursMin(String joueursMin) {
        this.joueursMin = joueursMin;
    }

    public String getJoueursMax() {
        return joueursMax;
    }

    public void setJoueursMax(String joueursMax) {
        this.joueursMax = joueursMax;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public List<String> getEtat() {
        return etat;
    }

    public void setEtat(List<String> etat) {
        this.etat = etat == null ? new ArrayList<>() : etat;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getPrixMin() {
        return prixMin;
    }

    public void setPrixMin(String prixMin) {
        this.prixMin = prixMin;
    }

    public String getPrixMax() {
        return prixMax;
    }

    public void setPrixMax(String prixMax) {
        this.prixMax = prixMax;
    }

    public String getTri() {
        return tri;
    }

    public void setTri(String tri) {
        this.tri = tri;
    }
}
