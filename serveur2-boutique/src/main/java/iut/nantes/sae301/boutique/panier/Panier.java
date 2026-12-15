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
 * La quantité d'un jeu est toujours limitée à son stock dans le magasin (pas d'autre plafond).
 * Serializable : Tomcat peut ainsi sauvegarder la session sur disque si besoin.
 */
public class Panier implements Serializable {

    private final LocalDateTime dateCreation = LocalDateTime.now();
    private final List<LignePanier> lignes = new ArrayList<>();

    /**
     * Ajoute un jeu (ou augmente sa quantité s'il est déjà dans le panier).
     * La quantité totale de ce jeu ne peut jamais dépasser son stock dans le magasin
     * (ex. un jeu d'occasion en un seul exemplaire : 1 au maximum).
     *
     * @param stockDisponible stock du jeu donné par le serveur 1 au moment de l'ajout
     * @throws IllegalArgumentException si la quantité est invalide ou dépasse le stock
     */
    public void ajouterJeu(Long idJeu, String titre, String etat, String nomImage, Double prix, int quantite,
                           int stockDisponible) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être au moins 1.");
        }
        LignePanier existante = trouver(idJeu);
        int nouvelleQuantite = quantite + (existante == null ? 0 : existante.getQuantite());
        if (nouvelleQuantite > stockDisponible) {
            throw new IllegalArgumentException(messageStock(titre, stockDisponible));
        }
        if (existante != null) {
            existante.setQuantite(nouvelleQuantite);
            existante.setPrixUnitaire(prix);
            existante.setStockDisponible(stockDisponible);
        } else {
            lignes.add(new LignePanier(idJeu, titre, etat, nomImage, prix, quantite, stockDisponible));
        }
    }

    /**
     * Change la quantité d'une ligne ; 0 retire la ligne.
     *
     * @throws IllegalArgumentException si la quantité est négative ou dépasse le stock du jeu
     */
    public void modifierQuantite(Long idJeu, int quantite) {
        LignePanier ligne = trouver(idJeu);
        if (ligne == null) {
            return;
        }
        if (quantite < 0) {
            throw new IllegalArgumentException("La quantité ne peut pas être négative.");
        }
        if (quantite > ligne.getQuantiteMax()) {
            throw new IllegalArgumentException(messageStock(ligne.getTitre(), ligne.getQuantiteMax()));
        }
        if (quantite == 0) {
            lignes.remove(ligne);
        } else {
            ligne.setQuantite(quantite);
        }
    }

    /**
     * Enregistre le stock à jour d'un jeu (donné par le serveur 1). Si le panier en contient plus,
     * la quantité est ramenée au stock (la ligne disparaît s'il n'y en a plus).
     *
     * @return true si la quantité du panier a dû être réduite
     */
    public boolean mettreAJourStock(Long idJeu, int stockDisponible) {
        LignePanier ligne = trouver(idJeu);
        if (ligne == null) {
            return false;
        }
        int stock = Math.max(0, stockDisponible);
        ligne.setStockDisponible(stock);
        if (ligne.getQuantite() <= stock) {
            return false;
        }
        if (stock == 0) {
            lignes.remove(ligne);
        } else {
            ligne.setQuantite(stock);
        }
        return true;
    }

    private static String messageStock(String titre, int stock) {
        if (stock <= 0) {
            return "« " + titre + " » n'est plus en stock.";
        }
        String combien = stock == 1 ? "qu'un seul exemplaire" : "que " + stock + " exemplaires";
        return "Il n'y a " + combien + " de « " + titre + " » en stock : impossible d'en mettre plus dans le panier.";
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
