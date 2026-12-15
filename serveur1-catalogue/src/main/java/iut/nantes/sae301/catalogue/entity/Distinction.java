package iut.nantes.sae301.catalogue.entity;

import jakarta.persistence.*;

/**
 * Prix obtenu par un jeu (diagramme : Distinction(idDistinction, nomPrix, annee)).
 * Affichée sous la forme "Nom + Année", par exemple "Spiel des Jahres 2001".
 */
@Entity
public class Distinction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDistinction;

    @Column(nullable = false, length = 120)
    private String nomPrix;

    @Column(nullable = false)
    private Integer annee;

    public Distinction() {
    }

    public Distinction(String nomPrix, Integer annee) {
        this.nomPrix = nomPrix;
        this.annee = annee;
    }

    public Long getIdDistinction() {
        return idDistinction;
    }

    public String getNomPrix() {
        return nomPrix;
    }

    public Integer getAnnee() {
        return annee;
    }

    /** Texte affiché sur la fiche du jeu. */
    public String getLibelle() {
        return nomPrix + " " + annee;
    }
}
