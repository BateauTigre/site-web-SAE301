package iut.nantes.sae301.boutique.entity;

import iut.nantes.sae301.boutique.regles.ReglesFidelite;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Commande d'un client (diagramme : Commande).
 * Une commande appartient à 1 client et contient 1..* lignes (OneToMany avec cascade, comme le cours).
 *
 * Cycle de vie : EN_COURS (stock réservé, en attente de paiement) -> PAYEE -> EXPEDIEE,
 * ou EN_COURS -> ANNULEE (le stock est alors rendu au serveur 1).
 */
@Entity
public class Commande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Numéro lisible donné au client, par exemple CMD-20261215-4F7A2C. */
    @Column(nullable = false, unique = true, length = 40)
    private String numero;

    @Column(nullable = false)
    private LocalDateTime dateCommande;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutCommande statut;

    @Column(length = 255)
    private String adresseLivraison;

    /** Montant à payer après réduction. */
    @Column(nullable = false)
    private Double montantTotal = 0.0;

    /** Réduction obtenue avec des points (0 si aucun palier utilisé). */
    private Double reduction = 0.0;

    /** Points dépensés pour la réduction (retirés au paiement). */
    private Integer pointsUtilises = 0;

    /** Points gagnés, crédités au paiement. */
    private Integer pointsGagnes = 0;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_client")
    private Client client;

    @OneToMany(mappedBy = "commande", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneCommande> lignes = new ArrayList<>();

    protected Commande() {
    }

    public Commande(String numero, Client client, String adresseLivraison) {
        this.numero = numero;
        this.client = client;
        this.adresseLivraison = adresseLivraison;
        this.dateCommande = LocalDateTime.now();
        this.statut = StatutCommande.EN_COURS;
    }

    public void ajouterLigne(LigneCommande ligne) {
        lignes.add(ligne);
        ligne.setCommande(this);
    }

    /**
     * Change le statut en respectant le cycle de vie ; toute autre transition est refusée.
     */
    public void changerStatut(StatutCommande nouveau) {
        boolean autorise = switch (statut) {
            case EN_COURS -> nouveau == StatutCommande.PAYEE || nouveau == StatutCommande.ANNULEE;
            case PAYEE -> nouveau == StatutCommande.EXPEDIEE;
            case EXPEDIEE, ANNULEE -> false;
        };
        if (!autorise) {
            throw new IllegalStateException("Impossible de passer de « " + statut.getLibelle()
                    + " » à « " + nouveau.getLibelle() + " ».");
        }
        statut = nouveau;
    }

    /** Somme des lignes, avant réduction. */
    public double getSousTotal() {
        double total = 0;
        for (LigneCommande ligne : lignes) {
            total = total + ligne.getSousTotal();
        }
        return ReglesFidelite.arrondir(total);
    }

    /** Recalcule et mémorise le montant à payer (sous-total moins la réduction). */
    public double calculerMontantTotal() {
        montantTotal = ReglesFidelite.arrondir(getSousTotal() - reduction);
        return montantTotal;
    }

    /** 10 points par euro entier payé (montant après réduction). */
    public int calculerPointsGagnes() {
        return (int) Math.floor(montantTotal) * ReglesFidelite.POINTS_PAR_EURO;
    }

    /**
     * Applique un palier de points (2000 ou 5000) et renvoie la réduction en euros.
     * Refusé si la commande n'est plus EN_COURS ou si la réduction dépasse le montant
     * ("sans dépassement de marge" : la boutique ne paie jamais pour le client).
     */
    public Double appliquerReductionPoints(int points) {
        if (statut != StatutCommande.EN_COURS) {
            throw new IllegalStateException("La réduction ne peut s'appliquer qu'à une commande en cours.");
        }
        double montantReduction = ReglesFidelite.reductionPourPalier(points);
        if (montantReduction >= getSousTotal()) {
            throw new IllegalArgumentException("La réduction de " + montantReduction
                    + " € dépasse le montant de la commande.");
        }
        this.reduction = montantReduction;
        this.pointsUtilises = points;
        calculerMontantTotal();
        return montantReduction;
    }

    /** Utilisé par le droit à l'oubli : la commande reste, l'adresse disparaît. */
    public void effacerAdresse() {
        adresseLivraison = null;
    }

    public List<LigneCommande> getLignes() {
        return lignes;
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public LocalDateTime getDateCommande() {
        return dateCommande;
    }

    /** Pour les données de démonstration uniquement. */
    public void setDateCommande(LocalDateTime dateCommande) {
        this.dateCommande = dateCommande;
    }

    public StatutCommande getStatut() {
        return statut;
    }

    public String getAdresseLivraison() {
        return adresseLivraison;
    }

    public void setAdresseLivraison(String adresseLivraison) {
        this.adresseLivraison = adresseLivraison;
    }

    public Double getMontantTotal() {
        return montantTotal;
    }

    public Double getReduction() {
        return reduction;
    }

    public Integer getPointsUtilises() {
        return pointsUtilises;
    }

    public Integer getPointsGagnes() {
        return pointsGagnes;
    }

    public void setPointsGagnes(Integer pointsGagnes) {
        this.pointsGagnes = pointsGagnes;
    }

    public Client getClient() {
        return client;
    }

    /** Nombre total d'articles. */
    public int getNombreArticles() {
        int total = 0;
        for (LigneCommande ligne : lignes) {
            total = total + ligne.getQuantite();
        }
        return total;
    }

    /** Date affichée dans les pages : "12/03/2026 à 14h05". */
    public String getDateTexte() {
        return FormatDate.jourHeure(dateCommande);
    }
}
