package iut.nantes.sae301.catalogue.entity;

import iut.nantes.sae301.catalogue.OutilsTest;
import iut.nantes.sae301.catalogue.observateur.ObservateurStock;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests des méthodes métier de Jeu : reserver, estEnRupture, reapprovisionner, modifierPrix, notifier. */
class JeuTest {

    @Test
    void reserverDecrementeLeStock() {
        Jeu jeu = OutilsTest.jeu("Azul", 39.99, 8, 2, 4, 5);
        assertTrue(jeu.reserver(3));
        assertEquals(2, jeu.getQuantiteStock());
    }

    @Test
    void reserverToutLeStockMetEnRupture() {
        Jeu jeu = OutilsTest.jeu("Azul", 39.99, 8, 2, 4, 2);
        assertFalse(jeu.estEnRupture());
        assertTrue(jeu.reserver(2));
        assertTrue(jeu.estEnRupture());
    }

    @Test
    void reserverPlusQueLeStockNeChangeRien() {
        Jeu jeu = OutilsTest.jeu("Azul", 39.99, 8, 2, 4, 2);
        assertFalse(jeu.reserver(3));
        assertEquals(2, jeu.getQuantiteStock());
    }

    @Test
    void reserverUneQuantiteNulleOuNegativeEstRefuse() {
        Jeu jeu = OutilsTest.jeu("Azul", 39.99, 8, 2, 4, 2);
        assertThrows(IllegalArgumentException.class, () -> jeu.reserver(0));
        assertThrows(IllegalArgumentException.class, () -> jeu.reserver(-1));
    }

    @Test
    void reapprovisionnerEtModifierPrix() {
        Jeu jeu = OutilsTest.jeu("Azul", 39.99, 8, 2, 4, 0);
        jeu.reapprovisionner(10);
        assertEquals(10, jeu.getQuantiteStock());
        assertThrows(IllegalArgumentException.class, () -> jeu.reapprovisionner(0));
        jeu.modifierPrix(35.0);
        assertEquals(35.0, jeu.getPrix());
        assertThrows(IllegalArgumentException.class, () -> jeu.modifierPrix(-2));
    }

    @Test
    void constructeurRefuseUnPrixOuUnStockNegatif() {
        assertThrows(IllegalArgumentException.class, () -> OutilsTest.jeu("X", -1, 8, 2, 4, 1));
        assertThrows(IllegalArgumentException.class, () -> OutilsTest.jeu("X", 10, 8, 2, 4, -1));
    }

    @Test
    void lesObservateursSontPrevenusAChaqueChangementDeStock() {
        Jeu jeu = OutilsTest.jeu("Azul", 39.99, 8, 2, 4, 5);
        ObservateurStock observateur = mock(ObservateurStock.class);
        jeu.ajouterObservateur(observateur);
        jeu.ajouterObservateur(observateur); // ajouté une seule fois

        jeu.reserver(1);
        jeu.reapprovisionner(1);
        verify(observateur, times(2)).mettreAJour(jeu);

        jeu.retirerObservateur(observateur);
        jeu.reserver(1);
        verifyNoMoreInteractions(observateur);
    }

    @Test
    void reservationRefuseeNeNotifiePas() {
        Jeu jeu = OutilsTest.jeu("Azul", 39.99, 8, 2, 4, 1);
        ObservateurStock observateur = mock(ObservateurStock.class);
        jeu.ajouterObservateur(observateur);
        jeu.reserver(5);
        verifyNoInteractions(observateur);
    }

    @Test
    void extensionEtJeuDeBase() {
        Jeu base = OutilsTest.jeu("Catan", 44.99, 10, 3, 4, 5);
        Jeu marins = OutilsTest.jeu("Catan – Marins", 39.99, 10, 3, 4, 5);
        marins.definirJeuDeBase(base);
        assertSame(base, marins.getJeuDeBase());
        assertTrue(base.getExtensions().contains(marins));
        marins.definirJeuDeBase(null);
        assertTrue(base.getExtensions().isEmpty());
    }
}
