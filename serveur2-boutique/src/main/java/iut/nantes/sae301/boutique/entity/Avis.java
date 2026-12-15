package iut.nantes.sae301.boutique.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Avis d'un client sur un jeu (amélioration mineure du dossier) : note de 1 à 5 et commentaire.
 * Réservé aux clients qui ont acheté le jeu (commande payée ou expédiée). Un avis par client et par jeu.
 * idJeu : identifiant du jeu du serveur 1, sans clé étrangère.
 */
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"id_client", "idJeu"}))
public class Avis {

    public static final int NOTE_MIN = 1;
    public static final int NOTE_MAX = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAvis;

    @Column(nullable = false)
    private Integer note;

    @Column(length = 1000)
    private String commentaire;

    @Column(nullable = false)
    private LocalDateTime dateAvis;

    @Column(nullable = false)
    private Long idJeu;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_client")
    private Client client;

    protected Avis() {
    }

    public Avis(Client client, Long idJeu, int note, String commentaire) {
        if (note < NOTE_MIN || note > NOTE_MAX) {
            throw new IllegalArgumentException("La note doit être comprise entre 1 et 5.");
        }
        this.client = client;
        this.idJeu = idJeu;
        this.note = note;
        this.commentaire = commentaire;
        this.dateAvis = LocalDateTime.now();
    }

    public Long getIdAvis() {
        return idAvis;
    }

    public Integer getNote() {
        return note;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public LocalDateTime getDateAvis() {
        return dateAvis;
    }

    public Long getIdJeu() {
        return idJeu;
    }

    public Client getClient() {
        return client;
    }

    public String getDateTexte() {
        return FormatDate.jour(dateAvis);
    }
}
