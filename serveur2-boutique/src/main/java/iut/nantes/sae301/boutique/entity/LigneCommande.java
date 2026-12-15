package iut.nantes.sae301.boutique.entity;

import iut.nantes.sae301.boutique.regles.ReglesFidelite;
import jakarta.persistence.*;

/**
 * Ligne d'une commande (diagramme : LigneCommande).
 *
 * titreJeu et prixUnitaire sont une COPIE prise au moment de l'achat (instantané comptable) :
 * si le prix change ensuite dans le catalogue, la facture ne change pas.
 * idJeu garde l'identifiant du jeu du serveur 1, SANS clé étrangère : les deux bases sont séparées.
 */
@Entity
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idJeu;

    @Column(nullable = false, length = 150)
    private String titreJeu;

    @Column(nullable = false)
    private Double prixUnitaire;

    @Column(nullable = false)
    private Integer quantite;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_commande")
    private Commande commande;

    protected LigneCommande() {
    }

    public LigneCommande(Long idJeu, String titreJeu, Double prixUnitaire, Integer quantite) {
        if (quantite == null || quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive.");
        }
        this.idJeu = idJeu;
        this.titreJeu = titreJeu;
        this.prixUnitaire = prixUnitaire;
        this.quantite = quantite;
    }

    public double getSousTotal() {
        return ReglesFidelite.arrondir(prixUnitaire * quantite);
    }

    public Long getId() {
        return id;
    }

    public Long getIdJeu() {
        return idJeu;
    }

    public String getTitreJeu() {
        return titreJeu;
    }

    public Double getPrixUnitaire() {
        return prixUnitaire;
    }

    public Integer getQuantite() {
        return quantite;
    }

    public Commande getCommande() {
        return commande;
    }

    void setCommande(Commande commande) {
        this.commande = commande;
    }
}
