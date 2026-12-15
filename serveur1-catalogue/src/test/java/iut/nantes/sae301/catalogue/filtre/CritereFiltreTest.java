package iut.nantes.sae301.catalogue.filtre;

import iut.nantes.sae301.catalogue.OutilsTest;
import iut.nantes.sae301.catalogue.entity.EtatJeu;
import iut.nantes.sae301.catalogue.entity.FormatJeu;
import iut.nantes.sae301.catalogue.entity.Jeu;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests du pattern Composite : chaque feuille, puis le nœud CritereEt. */
class CritereFiltreTest {

    private final Jeu jeuEnfant = OutilsTest.jeu("Croque Carotte", 29.99, 4, 2, 4, 5);
    private final Jeu jeuAdulte = OutilsTest.jeu("Ark Nova", 69.99, 14, 1, 4, 5);
    private final Jeu jeuDuo = OutilsTest.jeu("Puissance 4", 14.99, 6, 2, 2, 5);

    @Test
    void critereAgeGardeLesJeuxAccessiblesAuJoueur() {
        CritereAge sixAns = new CritereAge(6);
        assertTrue(sixAns.accepte(jeuEnfant));
        assertTrue(sixAns.accepte(jeuDuo), "un jeu 6+ convient à 6 ans");
        assertFalse(sixAns.accepte(jeuAdulte));
    }

    @Test
    void critereNbJoueursAccepteLesIntervallesQuiSeChevauchent() {
        assertTrue(new CritereNbJoueurs(2, 2).accepte(jeuDuo));
        assertTrue(new CritereNbJoueurs(1, 1).accepte(jeuAdulte), "Ark Nova se joue seul");
        assertFalse(new CritereNbJoueurs(5, 8).accepte(jeuEnfant));
        assertThrows(IllegalArgumentException.class, () -> new CritereNbJoueurs(4, 2));
    }

    @Test
    void critereThematiqueIgnoreLaCasse() {
        Jeu dixit = OutilsTest.jeu("Dixit", 34.99, EtatJeu.NEUF, FormatJeu.CARTES, LocalDate.of(2008, 1, 1), "Ambiance");
        assertTrue(new CritereThematique("ambiance").accepte(dixit));
        assertFalse(new CritereThematique("Enquête").accepte(dixit));
    }

    @Test
    void critereEtatDistingueNeufEtOccasion() {
        Jeu occasion = OutilsTest.jeu("Catan", 27.0, EtatJeu.OCCASION, FormatJeu.TUILES, null, "Plateau");
        assertTrue(new CritereEtat(EtatJeu.OCCASION).accepte(occasion));
        assertFalse(new CritereEtat(EtatJeu.NEUF).accepte(occasion));
    }

    @Test
    void critereFormat() {
        Jeu azul = OutilsTest.jeu("Azul", 39.99, EtatJeu.NEUF, FormatJeu.TUILES, null, "Plateau");
        assertTrue(new CritereFormat(FormatJeu.TUILES).accepte(azul));
        assertFalse(new CritereFormat(FormatJeu.CARTES).accepte(azul));
    }

    @Test
    void criterePrixBornesIncluses() {
        CriterePrix prix = new CriterePrix(14.99, 30);
        assertTrue(prix.accepte(jeuDuo));
        assertTrue(prix.accepte(jeuEnfant));
        assertFalse(prix.accepte(jeuAdulte));
        assertThrows(IllegalArgumentException.class, () -> new CriterePrix(50, 10));
    }

    @Test
    void critereEtVideAccepteTout() {
        CritereEt et = new CritereEt();
        assertTrue(et.accepte(jeuAdulte));
    }

    @Test
    void critereEtExigeTousLesCriteres() {
        CritereEt et = new CritereEt();
        et.ajouter(new CritereAge(6));
        et.ajouter(new CritereNbJoueurs(2, 2));
        assertTrue(et.accepte(jeuDuo));
        assertTrue(et.accepte(jeuEnfant));
        assertFalse(et.accepte(jeuAdulte));
        assertEquals(2, et.nombreDeCriteres());
    }

    @Test
    void critereEtPeutContenirUnAutreCritereEt() {
        CritereEt interieur = new CritereEt();
        interieur.ajouter(new CriterePrix(0, 20));
        CritereEt exterieur = new CritereEt();
        exterieur.ajouter(new CritereAge(6));
        exterieur.ajouter(interieur);
        assertTrue(exterieur.accepte(jeuDuo));
        assertFalse(exterieur.accepte(jeuEnfant), "trop cher");
    }

    @Test
    void critereEtSArreteAuPremierRefus() {
        CritereFiltre refuse = mock(CritereFiltre.class);
        CritereFiltre suivant = mock(CritereFiltre.class);
        when(refuse.accepte(jeuDuo)).thenReturn(false);
        CritereEt et = new CritereEt();
        et.ajouter(refuse);
        et.ajouter(suivant);

        assertFalse(et.accepte(jeuDuo));
        verify(suivant, never()).accepte(any());
    }

    @Test
    void retirerUnCritere() {
        CritereEt et = new CritereEt();
        CritereAge age = new CritereAge(3);
        et.ajouter(age);
        assertFalse(et.accepte(jeuDuo));
        et.retirer(age);
        assertTrue(et.accepte(jeuDuo));
    }
}
