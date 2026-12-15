package iut.nantes.sae301.catalogue.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Alerte de stock critique destinée à l'administrateur.
 * Elle est créée par l'observateur AlerteStockCritique (pattern Observer) et affichée
 * sur la page d'administration du serveur 2. L'envoi d'un e-mail est seulement simulé (journal).
 *
 * Elle est stockée dans la base 1 (stocks) car c'est le serveur 1 qui détecte le passage
 * sous le seuil : écart signalé dans le README (le prompt la plaçait côté serveur 2).
 */
@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String message;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    @Column(nullable = false)
    private boolean lue;

    /** Jeu concerné (identifiant simple, pour faire le lien dans l'interface). */
    private Long idJeu;

    public Notification() {
    }

    public Notification(String message, Long idJeu) {
        this.message = message;
        this.idJeu = idJeu;
        this.dateCreation = LocalDateTime.now();
        this.lue = false;
    }

    public Long getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public boolean isLue() {
        return lue;
    }

    public void marquerLue() {
        this.lue = true;
    }

    public Long getIdJeu() {
        return idJeu;
    }
}
