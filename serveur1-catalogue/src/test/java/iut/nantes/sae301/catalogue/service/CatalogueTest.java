package iut.nantes.sae301.catalogue.service;

import iut.nantes.sae301.catalogue.OutilsTest;
import iut.nantes.sae301.catalogue.entity.Jeu;
import iut.nantes.sae301.catalogue.filtre.CritereAge;
import iut.nantes.sae301.catalogue.tri.TriParPrix;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Catalogue.filtrerEtTrier : combine le filtre Composite et la stratégie de tri. */
class CatalogueTest {

    private final Jeu a = OutilsTest.jeu("A", 30, 12, 2, 4, 1);
    private final Jeu b = OutilsTest.jeu("B", 10, 6, 2, 4, 1);
    private final Jeu c = OutilsTest.jeu("C", 20, 3, 2, 4, 1);

    @Test
    void sansFiltreNiTriRendTousLesJeuxDansLOrdre() {
        Catalogue catalogue = new Catalogue(List.of(a, b, c));
        assertEquals(List.of(a, b, c), catalogue.filtrerEtTrier(null, null));
    }

    @Test
    void filtreEtTriSontAppliques() {
        Catalogue catalogue = new Catalogue(List.of(a, b, c));
        List<Jeu> resultat = catalogue.filtrerEtTrier(new CritereAge(6), new TriParPrix(true));
        assertEquals(List.of(b, c), resultat);
        assertEquals(3, catalogue.getJeux().size(), "la liste d'origine n'est pas modifiée");
    }
}
