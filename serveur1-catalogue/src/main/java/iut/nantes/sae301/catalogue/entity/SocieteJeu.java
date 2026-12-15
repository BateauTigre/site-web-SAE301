package iut.nantes.sae301.catalogue.entity;

import jakarta.persistence.*;

/**
 * Société qui édite un jeu (diagramme : SocieteJeu(idSociete, nom)).
 * Un jeu est édité par exactement une société (association @ManyToOne côté Jeu).
 */
@Entity
@Table(name = "societe_jeu")
public class SocieteJeu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idSociete;

    @Column(nullable = false, unique = true, length = 120)
    private String nom;

    public SocieteJeu() {
    }

    public SocieteJeu(String nom) {
        this.nom = nom;
    }

    public Long getIdSociete() {
        return idSociete;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }
}
