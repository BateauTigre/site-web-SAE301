package iut.nantes.sae301.commun;

import java.time.LocalDate;
import java.util.List;

/**
 * Fiche d'un jeu telle que le serveur 1 l'envoie au serveur 2 (en JSON).
 *
 * C'est un "record" Java : une classe de données immuable dont Java écrit tout seul
 * le constructeur, les accesseurs (titre(), prix()...), equals, hashCode et toString.
 * Les JSP y accèdent normalement avec ${jeu.titre}.
 *
 * etat vaut "NEUF" ou "OCCASION" ; format reprend l'enum FormatJeu du serveur 1.
 */
public record JeuDto(
        Long idJeu,
        String titre,
        String description,
        Double prix,
        String etat,
        String format,
        Integer ageMinimum,
        Integer nbJoueursMin,
        Integer nbJoueursMax,
        Integer dureePartie,
        String nomImage,
        Integer quantiteStock,
        LocalDate dateParution,
        Long idSociete,
        String societe,
        List<String> categories,
        List<String> distinctions,
        JeuResumeDto jeuDeBase,
        List<JeuResumeDto> extensions) {

    /** Seuil sous lequel le site affiche le nombre exact d'exemplaires (règle du dossier). */
    public static final int SEUIL_VISIBILITE_STOCK = 5;

    /** Image affichée pour un jeu ajouté sans illustration. */
    public static final String IMAGE_PAR_DEFAUT = "a-venir.svg";

    /** Vrai si plus aucun exemplaire n'est disponible. */
    public boolean enRupture() {
        return quantiteStock == null || quantiteStock <= 0;
    }

    /** Vrai s'il reste quelques exemplaires seulement (entre 1 et 4). */
    public boolean stockLimite() {
        return !enRupture() && quantiteStock < SEUIL_VISIBILITE_STOCK;
    }

    /** Texte "2 à 4 joueurs", "2 joueurs"... utilisé dans les vues. */
    public String joueursTexte() {
        if (nbJoueursMin == null || nbJoueursMax == null) {
            return "";
        }
        if (nbJoueursMin.equals(nbJoueursMax)) {
            return nbJoueursMin + (nbJoueursMin == 1 ? " joueur" : " joueurs");
        }
        return nbJoueursMin + " à " + nbJoueursMax + " joueurs";
    }

    /** Nom du fichier image à afficher : l'image du jeu, ou une image générique s'il n'en a pas. */
    public String image() {
        return nomImage == null || nomImage.isBlank() ? IMAGE_PAR_DEFAUT : nomImage;
    }
}
