package iut.nantes.sae301.boutique.entity;

import jakarta.persistence.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

/**
 * Classe abstraite des utilisateurs authentifiés (diagramme : Utilisateur).
 * Client et Administrateur en héritent.
 *
 * HORS COURS : héritage JPA. On utilise la stratégie la plus simple, SINGLE_TABLE :
 * clients et administrateurs sont rangés dans UNE seule table "utilisateur" ; la colonne "role"
 * (CLIENT ou ADMIN) indique de quelle classe est chaque ligne. Les colonnes propres aux clients
 * (nom, adresse...) restent vides pour un administrateur.
 *
 * Le login est l'adresse e-mail. Le mot de passe n'est JAMAIS stocké en clair : seulement son
 * empreinte BCrypt (hachage + sel), qu'on ne peut pas "déchiffrer".
 */
@Entity
@Table(name = "utilisateur")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role")
public abstract class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String login;

    /** Empreinte BCrypt du mot de passe (60 caractères). */
    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false)
    private LocalDateTime dateInscription;

    /** Consentement RGPD donné à l'inscription (case obligatoire) et sa date. */
    @Column(nullable = false)
    private boolean consentementRgpd;

    private LocalDateTime dateConsentement;

    protected Utilisateur() {
    }

    protected Utilisateur(String login, String passwordHache, boolean consentementRgpd) {
        this.login = login;
        this.password = passwordHache;
        this.dateInscription = LocalDateTime.now();
        this.consentementRgpd = consentementRgpd;
        this.dateConsentement = consentementRgpd ? LocalDateTime.now() : null;
    }

    /**
     * Vérifie le mot de passe saisi (diagramme : seConnecter). L'encodeur recalcule l'empreinte
     * avec le sel stocké et la compare. La session est ensuite ouverte par le contrôleur.
     */
    public boolean seConnecter(String motDePasseSaisi, PasswordEncoder encodeur) {
        return motDePasseSaisi != null && encodeur.matches(motDePasseSaisi, password);
    }

    /** "CLIENT" ou "ADMIN" : rôle mémorisé dans la session après connexion. */
    public abstract String getRole();

    public Long getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    protected void setLogin(String login) {
        this.login = login;
    }

    protected void setPassword(String passwordHache) {
        this.password = passwordHache;
    }

    public LocalDateTime getDateInscription() {
        return dateInscription;
    }

    public boolean isConsentementRgpd() {
        return consentementRgpd;
    }

    protected void setConsentementRgpd(boolean consentementRgpd) {
        this.consentementRgpd = consentementRgpd;
    }

    public LocalDateTime getDateConsentement() {
        return dateConsentement;
    }

    public String getDateInscriptionTexte() {
        return FormatDate.jour(dateInscription);
    }

    public String getDateConsentementTexte() {
        return FormatDate.jourHeure(dateConsentement);
    }
}
