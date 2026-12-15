package iut.nantes.sae301.boutique.panier;

import iut.nantes.sae301.boutique.regles.ReglesFidelite;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Panier d'achat (diagramme : Panier). Il est rangé dans la session HTTP (attribut "panier"),
 * pas en base : un visiteur non connecté peut donc avoir un panier, et il le garde quand il se connecte.
 * Serializable : Tomcat peut ainsi sauvegarder la session sur disque si besoin.
 */
public class Panier implements Serializable {

    /** Quantité maximale d'un même jeu dans un panier (limite raisonnable). */
    public static final int QUANTITE_MAX_PAR_JEU = 10;

    private final LocalDateTime dateCreation = LocalDateTime.now();
    private final List<LignePanier> lignes = new ArrayList<>();

    /**
     * Ajoute un jeu (ou augmente sa quantité s'il est déjà dans le panier).
     *
     * @throws IllegalArgumentException si la quantité est invalide ou dépasse le maximum autorisé
     */
    public void ajouterJeu(Long idJeu, String titre, String etat, String nomImage, Double prix, int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être au moins 1.");
        }
        LignePanier existante = trouver(idJeu);
        if (existante != null) {
            int nouvelleQuantite = existante.getQuantite() + quantite;
            if (nouvelleQuantite > QUANTITE_MAX_PAR_JEU) {
                throw new IllegalArgumentException("Vous ne pouvez pas commander plus de " + QUANTITE_MAX_PAR_JEU
                        + " exemplaires d'un même jeu.");
            }
            existante.setQuantite(nouvelleQuantite);
            existante.setPrixUnitaire(prix);
        } else {
            if (quantite > QUANTITE_MAX_PAR_JEU) {
                throw new IllegalArgumentException("Vous ne pouvez pas commander plus de " + QUANTITE_MAX_PAR_JEU
                        + " exemplaires d'un même jeu.");
            }
            lignes.add(new LignePanier(idJeu, titre, etat, nomImage, prix, quantite));
        }
    }

    /** Change la quantité d'une ligne ; 0 retire la ligne. */
    public void modifierQuantite(Long idJeu, int quantite) {
        if (quantite < 0 || quantite > QUANTITE_MAX_PAR_JEU) {
            throw new IllegalArgumentException("La quantité doit être comprise entre 0 et " + QUANTITE_MAX_PAR_JEU + ".");
        }
        LignePanier ligne = trouver(idJeu);
        if (ligne == null) {
            return;
        }
        if (quantite == 0) {
            lignes.remove(ligne);
        } else {
            ligne.setQuantite(quantite);
        }
    }

    /** Met à jour le prix d'une ligne (prix renvoyé par le serveur 1 lors de la réservation). */
    public void mettreAJourPrix(Long idJeu, Double prix) {
        LignePanier ligne = trouver(idJeu);
        if (ligne != null && prix != null) {
            ligne.setPrixUnitaire(prix);
        }
    }

    public void retirerLigne(Long idJeu) {
        lignes.removeIf(ligne -> ligne.getIdJeu().equals(idJeu));
    }

    public double calculerTotal() {
        double total = 0;
        for (LignePanier ligne : lignes) {
            total = total + ligne.getSousTotal();
        }
        return ReglesFidelite.arrondir(total);
    }

    public void vider() {
        lignes.clear();
    }

    /** Liste en lecture seule : on passe par les méthodes du panier pour la modifier. */
    public List<LignePanier> getLignes() {
        return Collections.unmodifiableList(lignes);
    }

    public boolean estVide() {
        return lignes.isEmpty();
    }

    public int getNombreArticles() {
        int total = 0;
        for (LignePanier ligne : lignes) {
            total = total + ligne.getQuantite();
        }
        return total;
    }

    /** Quantité déjà présente pour un jeu (0 s'il n'est pas dans le panier). */
    public int quantiteDe(Long idJeu) {
        LignePanier ligne = trouver(idJeu);
        return ligne == null ? 0 : ligne.getQuantite();
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    // Pour les JSP (EL) : ${panier.total}
    public double getTotal() {
        return calculerTotal();
    }

    public boolean isVide() {
        return estVide();
    }

    private LignePanier trouver(Long idJeu) {
        for (LignePanier ligne : lignes) {
            if (ligne.getIdJeu().equals(idJeu)) {
                return ligne;
            }
        }
        return null;
    }
}
