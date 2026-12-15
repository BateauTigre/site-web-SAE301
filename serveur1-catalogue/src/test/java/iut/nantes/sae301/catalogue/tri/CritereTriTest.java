package iut.nantes.sae301.catalogue.tri;

import iut.nantes.sae301.catalogue.OutilsTest;
import iut.nantes.sae301.catalogue.entity.EtatJeu;
import iut.nantes.sae301.catalogue.entity.FormatJeu;
import iut.nantes.sae301.catalogue.entity.Jeu;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/** Tests du pattern Strategy : chaque tri est testé séparément (demandé par le dossier). */
class CritereTriTest {

    private final Jeu cher = OutilsTest.jeu("Ark Nova", 69.99, EtatJeu.NEUF, FormatJeu.CARTES, LocalDate.of(2021, 1, 1));
    private final Jeu pasCher = OutilsTest.jeu("Uno", 9.99, EtatJeu.NEUF, FormatJeu.CARTES, LocalDate.of(1971, 1, 1));
    private final Jeu accent = OutilsTest.jeu("Échecs", 30, EtatJeu.NEUF, FormatJeu.BOIS, null);

    @Test
    void triParPrixCroissantEtDecroissant() {
        assertTrue(new TriParPrix(true).comparer(pasCher, cher) < 0);
        assertTrue(new TriParPrix(false).comparer(pasCher, cher) > 0);
        assertEquals(0, new TriParPrix(true).comparer(cher, cher));
    }

    @Test
    void triParTitreRespecteLesAccents() {
        TriParTitre tri = new TriParTitre();
        assertTrue(tri.comparer(cher, accent) < 0, "Ark avant Échecs");
        assertTrue(tri.comparer(accent, pasCher) < 0, "Échecs avant Uno (É rangé avec les E)");
    }

    @Test
    void triParDateDuPlusRecentAuPlusAncien() {
        TriParDateParution tri = new TriParDateParution();
        assertTrue(tri.comparer(cher, pasCher) < 0, "2021 avant 1971");
        assertTrue(tri.comparer(accent, pasCher) > 0, "sans date : à la fin");
        assertTrue(tri.comparer(pasCher, accent) < 0);
        assertEquals(0, tri.comparer(accent, accent));
    }
}
