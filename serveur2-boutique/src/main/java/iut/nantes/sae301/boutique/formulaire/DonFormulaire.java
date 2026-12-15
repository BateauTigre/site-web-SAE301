package iut.nantes.sae301.boutique.formulaire;

import iut.nantes.sae301.boutique.entity.EtatDon;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Champs de la fiche de don (titre, éditeur, état estimé, prix d'achat, complet ou non,
 * pièces manquantes, description). Les photos arrivent à part (MultipartFile).
 */
public class DonFormulaire {

    private String titreJeu;
    private String editeur;
    private String etat;
    private String prixAchat;
    private String complet;
    private String piecesManquantes;
    private String description;

    public Map<String, String> valider() {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (Saisie.estVide(titreJeu) || Saisie.tropLong(titreJeu, 150)) {
            erreurs.put("titreJeu", "Indiquez le titre du jeu (150 caractères maximum).");
        }
        if (Saisie.tropLong(editeur, 120)) {
            erreurs.put("editeur", "120 caractères maximum.");
        }
        if (getEtatDon() == null) {
            erreurs.put("etat", "Choisissez l'état estimé du jeu.");
        }
        if (!Saisie.estVide(prixAchat)) {
            Double prix = Saisie.decimal(prixAchat);
            if (prix == null || prix < 0 || prix > 10000) {
                erreurs.put("prixAchat", "Le prix d'achat doit être un nombre entre 0 et 10 000 €.");
            }
        }
        if (!"oui".equals(complet) && !"non".equals(complet)) {
            erreurs.put("complet", "Indiquez si le jeu est complet.");
        }
        if ("non".equals(complet) && Saisie.estVide(piecesManquantes)) {
            erreurs.put("piecesManquantes", "Listez les pièces manquantes.");
        }
        if (Saisie.tropLong(piecesManquantes, 500)) {
            erreurs.put("piecesManquantes", "500 caractères maximum.");
        }
        if (Saisie.tropLong(description, 1000)) {
            erreurs.put("description", "1000 caractères maximum.");
        }
        return erreurs;
    }

    public EtatDon getEtatDon() {
        if (Saisie.estVide(etat)) {
            return null;
        }
        try {
            return EtatDon.valueOf(etat.trim());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public boolean isEstComplet() {
        return "oui".equals(complet);
    }

    public String getTitreJeu() {
        return titreJeu;
    }

    public void setTitreJeu(String titreJeu) {
        this.titreJeu = titreJeu;
    }

    public String getEditeur() {
        return editeur;
    }

    public void setEditeur(String editeur) {
        this.editeur = editeur;
    }

    public String getEtat() {
        return etat;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }

    public String getPrixAchat() {
        return prixAchat;
    }

    public void setPrixAchat(String prixAchat) {
        this.prixAchat = prixAchat;
    }

    public String getComplet() {
        return complet;
    }

    public void setComplet(String complet) {
        this.complet = complet;
    }

    public String getPiecesManquantes() {
        return piecesManquantes;
    }

    public void setPiecesManquantes(String piecesManquantes) {
        this.piecesManquantes = piecesManquantes;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
