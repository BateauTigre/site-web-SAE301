package iut.nantes.sae301.boutique.formulaire;

/**
 * Petites fonctions de lecture des champs de formulaire. Les formulaires reçoivent du TEXTE
 * (String) : on le convertit nous-mêmes, ce qui évite les erreurs 400 de Spring quand
 * un utilisateur tape "abc" dans un champ numérique. Une valeur illisible donne null.
 */
public final class Saisie {

    private Saisie() {
    }

    public static boolean estVide(String valeur) {
        return valeur == null || valeur.isBlank();
    }

    /** Texte sans espaces autour, ou null s'il est vide. */
    public static String nettoyer(String valeur) {
        return estVide(valeur) ? null : valeur.trim();
    }

    public static Integer entier(String valeur) {
        if (estVide(valeur)) {
            return null;
        }
        try {
            return Integer.valueOf(valeur.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Long entierLong(String valeur) {
        if (estVide(valeur)) {
            return null;
        }
        try {
            return Long.valueOf(valeur.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Accepte la virgule française ("12,50") comme le point. */
    public static Double decimal(String valeur) {
        if (estVide(valeur)) {
            return null;
        }
        try {
            double nombre = Double.parseDouble(valeur.trim().replace(',', '.'));
            return Double.isFinite(nombre) ? nombre : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Vrai si le texte dépasse la longueur maximale autorisée. */
    public static boolean tropLong(String valeur, int max) {
        return valeur != null && valeur.length() > max;
    }
}
