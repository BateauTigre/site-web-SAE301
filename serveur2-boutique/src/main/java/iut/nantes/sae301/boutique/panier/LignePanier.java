package iut.nantes.sae301.boutique.panier;

import iut.nantes.sae301.boutique.regles.ReglesFidelite;

import java.io.Serializable;

/**
 * Ligne du panier (diagramme : LignePanier). Elle garde une copie des informations du jeu
 * (titre, prix, image) pour afficher le panier sans rappeler le serveur 1 à chaque page.
 * Le prix définitif est celui renvoyé par le serveur 1 au moment de la réservation.
 * Elle garde aussi le stock disponible, pour ne jamais laisser mettre plus d'exemplaires qu'il n'y en a.
 */
public class LignePanier implements Serializable {

    private final Long idJeu;
    private final String titre;
    private final String etat;
    private final String nomImage;
    private Double prixUnitaire;
    private int quantite;
    /** Exemplaires disponibles au serveur 1 lors du dernier contact : la quantité ne peut pas le dépasser. */
    private int stockDisponible;

    public LignePanier(Long idJeu, String titre, String etat, String nomImage, Double prixUnitaire, int quantite,
                       int stockDisponible) {
        this.idJeu = idJeu;
        this.titre = titre;
        this.etat = etat;
        this.nomImage = nomImage;
        this.prixUnitaire = prixUnitaire;
        this.quantite = quantite;
        this.stockDisponible = stockDisponible;
    }

    public double getSousTotal() {
        return ReglesFidelite.arrondir(prixUnitaire * quantite);
    }

    public Long getIdJeu() {
        return idJeu;
    }

    public String getTitre() {
        return titre;
    }

    public String getEtat() {
        return etat;
    }

    public String getNomImage() {
        return nomImage;
    }

    public Double getPrixUnitaire() {
        return prixUnitaire;
    }

    void setPrixUnitaire(Double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public int getQuantite() {
        return quantite;
    }

    void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    /** Quantité maximale de cette ligne = stock du jeu dans le magasin (utilisé par la JSP du panier). */
    public int getQuantiteMax() {
        return stockDisponible;
    }

    void setStockDisponible(int stockDisponible) {
        this.stockDisponible = stockDisponible;
    }
}
