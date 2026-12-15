package iut.nantes.sae301.catalogue.filtre;

import iut.nantes.sae301.catalogue.exception.CritereInvalideException;
import iut.nantes.sae301.catalogue.tri.TriParDateParution;
import iut.nantes.sae301.catalogue.tri.TriParPrix;
import iut.nantes.sae301.catalogue.tri.TriParTitre;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Vérification des critères saisis (diagramme d'activités "Filtrage du catalogue"). */
class CriteresRechercheTest {

    @Test
    void aucunParametreDonneUnFiltreVide() {
        CritereEt filtre = CriteresRecherche.construireFiltre(null, "", " ", null, null, null, null, null);
        assertEquals(0, filtre.nombreDeCriteres());
    }

    @Test
    void chaqueParametreRempliAjouteUneFeuille() {
        CritereEt filtre = CriteresRecherche.construireFiltre("6", "2", "4", "Ambiance", List.of("NEUF"),
                "CARTES", "5", "30,50");
        assertEquals(6, filtre.nombreDeCriteres());
    }

    @Test
    void lesDeuxEtatsCochesNeFiltrentPas() {
        CritereEt filtre = CriteresRecherche.construireFiltre(null, null, null, null, List.of("NEUF", "OCCASION"),
                null, null, null);
        assertEquals(0, filtre.nombreDeCriteres());
    }

    @Test
    void valeursInvalidesRefusees() {
        assertThrows(CritereInvalideException.class,
                () -> CriteresRecherche.construireFiltre("abc", null, null, null, null, null, null, null));
        assertThrows(CritereInvalideException.class,
                () -> CriteresRecherche.construireFiltre("7", null, null, null, null, null, null, null));
        assertThrows(CritereInvalideException.class,
                () -> CriteresRecherche.construireFiltre(null, "5", "2", null, null, null, null, null));
        assertThrows(CritereInvalideException.class,
                () -> CriteresRecherche.construireFiltre(null, null, null, null, List.of("ABIME"), null, null, null));
        assertThrows(CritereInvalideException.class,
                () -> CriteresRecherche.construireFiltre(null, null, null, null, null, "ORIGAMI", null, null));
        assertThrows(CritereInvalideException.class,
                () -> CriteresRecherche.construireFiltre(null, null, null, null, null, null, "-3", null));
        assertThrows(CritereInvalideException.class,
                () -> CriteresRecherche.construireFiltre(null, null, null, null, null, null, "40", "10"));
    }

    @Test
    void choixDuTri() {
        assertInstanceOf(TriParDateParution.class, CriteresRecherche.construireTri(null));
        assertInstanceOf(TriParPrix.class, CriteresRecherche.construireTri("prix"));
        assertInstanceOf(TriParPrix.class, CriteresRecherche.construireTri("prix-desc"));
        assertInstanceOf(TriParTitre.class, CriteresRecherche.construireTri("titre"));
        assertThrows(CritereInvalideException.class, () -> CriteresRecherche.construireTri("hasard"));
    }
}
