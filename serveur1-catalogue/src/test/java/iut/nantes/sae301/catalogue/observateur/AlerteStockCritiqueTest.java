package iut.nantes.sae301.catalogue.observateur;

import iut.nantes.sae301.catalogue.OutilsTest;
import iut.nantes.sae301.catalogue.entity.Jeu;
import iut.nantes.sae301.catalogue.entity.Notification;
import iut.nantes.sae301.catalogue.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests du pattern Observer : l'alerte se déclenche quand le stock passe sous le seuil. */
class AlerteStockCritiqueTest {

    private NotificationRepository repository;
    private AlerteStockCritique alerte;

    @BeforeEach
    void preparer() {
        repository = mock(NotificationRepository.class);
        alerte = new AlerteStockCritique(repository, "admin@test.fr");
    }

    @Test
    void seuilParDefautDuRapportDeConception() {
        assertEquals(5, AlerteStockCritique.SEUIL_ALERTE);
        assertEquals(5, alerte.getSeuil());
    }

    @Test
    void reservationQuiPasseSousLeSeuilCreeUneNotification() {
        Jeu jeu = OutilsTest.jeu("Cluedo", 34.99, 8, 2, 6, 6);
        jeu.ajouterObservateur(alerte);

        jeu.reserver(1); // stock 5 : pas sous le seuil
        verifyNoInteractions(repository);

        jeu.reserver(1); // stock 4 : alerte
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(captor.capture());
        assertTrue(captor.getValue().getMessage().contains("Cluedo"));
        assertTrue(captor.getValue().getMessage().contains("4"));
        assertFalse(captor.getValue().isLue());
    }

    @Test
    void ruptureDeStockSignaleeCommeTelle() {
        Jeu jeu = OutilsTest.jeu("Cluedo", 34.99, 8, 2, 6, 1);
        jeu.ajouterObservateur(alerte);
        jeu.reserver(1);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(captor.capture());
        assertTrue(captor.getValue().getMessage().startsWith("Rupture de stock"));
    }

    @Test
    void seuilModifiableParLAdministrateur() {
        alerte.modifierSeuil(2);
        Jeu jeu = OutilsTest.jeu("Cluedo", 34.99, 8, 2, 6, 4);
        jeu.ajouterObservateur(alerte);
        jeu.reserver(1); // stock 3 >= 2 : pas d'alerte
        verifyNoInteractions(repository);
        jeu.reserver(2); // stock 1 < 2 : alerte
        verify(repository, times(1)).save(any(Notification.class));
        assertThrows(IllegalArgumentException.class, () -> alerte.modifierSeuil(-1));
    }
}
