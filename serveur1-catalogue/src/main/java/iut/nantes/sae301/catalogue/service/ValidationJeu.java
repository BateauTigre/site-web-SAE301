package iut.nantes.sae301.catalogue.service;

import iut.nantes.sae301.catalogue.entity.EtatJeu;
import iut.nantes.sae301.catalogue.entity.FormatJeu;
import iut.nantes.sae301.commun.JeuFormulaireDto;

/**
 * Vérifications d'un jeu envoyé par l'administration. Le serveur 2 vérifie déjà le formulaire
 * champ par champ ; le serveur 1 revérifie quand même (on ne fait jamais confiance à un appelant).
 * En cas de problème : IllegalArgumentException, transformée en réponse HTTP 400.
 */
public final class ValidationJeu {

    private ValidationJeu() {
    }

    public static void valider(JeuFormulaireDto f) {
        if (f == null) {
            throw new IllegalArgumentException("Aucune donnée reçue.");
        }
        if (f.titre() == null || f.titre().isBlank() || f.titre().length() > 150) {
            throw new IllegalArgumentException("Le titre est obligatoire (150 caractères maximum).");
        }
        if (f.description() != null && f.description().length() > 2000) {
            throw new IllegalArgumentException("La description dépasse 2000 caractères.");
        }
        if (f.prix() == null || f.prix() <= 0) {
            throw new IllegalArgumentException("Le prix doit être strictement positif.");
        }
        try {
            EtatJeu.valueOf(String.valueOf(f.etat()));
            FormatJeu.valueOf(String.valueOf(f.format()));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("État ou format inconnu.");
        }
        if (f.ageMinimum() == null || f.ageMinimum() < 0 || f.ageMinimum() > 99) {
            throw new IllegalArgumentException("L'âge minimum doit être compris entre 0 et 99.");
        }
        if (f.nbJoueursMin() == null || f.nbJoueursMax() == null || f.nbJoueursMin() < 1
                || f.nbJoueursMin() > f.nbJoueursMax()) {
            throw new IllegalArgumentException("Nombre de joueurs incohérent.");
        }
        if (f.dureePartie() != null && f.dureePartie() <= 0) {
            throw new IllegalArgumentException("La durée doit être positive.");
        }
        if (f.quantiteStock() == null || f.quantiteStock() < 0) {
            throw new IllegalArgumentException("Le stock ne peut pas être négatif.");
        }
        if (f.nomImage() != null && !f.nomImage().isBlank() && !f.nomImage().matches("[a-z0-9-]+\\.(svg|jpg|jpeg|png|webp)")) {
            throw new IllegalArgumentException("Nom d'image invalide.");
        }
        if (f.categories() == null || f.categories().isEmpty()) {
            throw new IllegalArgumentException("Choisissez au moins une thématique.");
        }
    }
}
