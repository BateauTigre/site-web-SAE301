package iut.nantes.sae301.catalogue.observateur;

import iut.nantes.sae301.catalogue.entity.Jeu;
import iut.nantes.sae301.catalogue.entity.Notification;
import iut.nantes.sae301.catalogue.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * PATTERN : Observer. Rôle : OBSERVATEUR CONCRET.
 * Pourquoi ici : besoin FN "alertes de stock critique". Quand le stock d'un jeu passe sous le seuil,
 * l'administrateur est averti : une Notification est enregistrée (affichée sur la page admin)
 * et l'envoi d'un e-mail est simulé dans le journal (pas de vrai serveur SMTP).
 *
 * C'est un bean Spring (@Component) : une seule instance (Singleton fourni par Spring)
 * partagée par toutes les réservations, donc un seul seuil pour toute la boutique.
 * Le seuil est modifiable par l'administrateur (modifierSeuil) ; il n'est pas enregistré en base
 * et revient à SEUIL_ALERTE au redémarrage (limite notée dans le README).
 */
@Component
public class AlerteStockCritique implements ObservateurStock {

    /** Seuil par défaut fixé par le rapport de conception. */
    public static final int SEUIL_ALERTE = 5;

    private static final Logger journal = LoggerFactory.getLogger(AlerteStockCritique.class);

    private int seuil = SEUIL_ALERTE;

    @Autowired
    private NotificationRepository notificationRepository;

    @Value("${catalogue.alerte.destinataire:admin@ludotheque-sae301.fr}")
    private String destinataire;

    public AlerteStockCritique() {
    }

    /** Constructeur pratique pour les tests unitaires (sans Spring). */
    public AlerteStockCritique(NotificationRepository notificationRepository, String destinataire) {
        this.notificationRepository = notificationRepository;
        this.destinataire = destinataire;
    }

    /** Appelée par Jeu.notifier() à chaque changement de stock. */
    @Override
    public void mettreAJour(Jeu jeu) {
        if (jeu.getQuantiteStock() < seuil) {
            String message;
            if (jeu.estEnRupture()) {
                message = "Rupture de stock : « " + jeu.getTitre() + " » (" + jeu.getEtat().getLibelle()
                        + ") n'a plus aucun exemplaire.";
            } else {
                message = "Stock critique : « " + jeu.getTitre() + " » (" + jeu.getEtat().getLibelle()
                        + ") n'a plus que " + jeu.getQuantiteStock() + " exemplaire(s) (seuil : " + seuil + ").";
            }
            envoyerNotification(destinataire, message, jeu.getIdJeu());
        }
    }

    /**
     * Enregistre l'alerte pour la page d'administration et simule l'e-mail dans le journal.
     */
    public void envoyerNotification(String admin, String message, Long idJeu) {
        journal.warn("[E-MAIL SIMULÉ] À : {} | {}", admin, message);
        notificationRepository.save(new Notification(message, idJeu));
    }

    public int getSeuil() {
        return seuil;
    }

    /** Change le seuil d'alerte (refusé s'il est négatif). */
    public void modifierSeuil(int nouveauSeuil) {
        if (nouveauSeuil < 0) {
            throw new IllegalArgumentException("Le seuil d'alerte ne peut pas être négatif");
        }
        this.seuil = nouveauSeuil;
    }
}
