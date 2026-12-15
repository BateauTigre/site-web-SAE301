package iut.nantes.sae301.catalogue.entity;

import jakarta.persistence.*;

/**
 * Thématique d'un jeu (diagramme : Categorie(idCategorie, libelle)).
 * Exemples : Ambiance, Plateau, Coopératif, Enquête... Un jeu relève de 1..* catégories.
 */
@Entity
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCategorie;

    @Column(nullable = false, unique = true, length = 60)
    private String libelle;

    public Categorie() {
    }

    public Categorie(String libelle) {
        this.libelle = libelle;
    }

    public Long getIdCategorie() {
        return idCategorie;
    }

    public String getLibelle() {
        return libelle;
    }
}
