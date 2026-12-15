package iut.nantes.sae301.boutique.recompense;

import iut.nantes.sae301.boutique.entity.EtatDon;
import iut.nantes.sae301.boutique.entity.FicheDon;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Patterns Strategy + Factory des dons : bonne stratégie choisie, bon nombre de points. */
class RecompenseTest {

    private FicheDon fiche(boolean complet) {
        return new FicheDon("Pandemic", null, EtatDon.BON, 40.0, complet, complet ? null : "2 cubes", null, "DON-T");
    }

    @Test
    void laFabriqueChoisitLaStrategieSelonLaCompletude() {
        assertInstanceOf(RecompenseDonComplet.class, RecompenseFactory.fabrique(fiche(true)));
        assertInstanceOf(RecompenseDonIncomplet.class, RecompenseFactory.fabrique(fiche(false)));
    }

    @Test
    void donCompletCinquantePourCentDuPrixValideFoisDix() {
        StrategieRecompense strategie = new RecompenseDonComplet();
        assertEquals(150, strategie.calculerPoints(fiche(true), 30.0));
        assertEquals(125, strategie.calculerPoints(fiche(true), 24.99), "arrondi au point le plus proche");
        assertThrows(IllegalArgumentException.class, () -> strategie.calculerPoints(fiche(true), 0));
    }

    @Test
    void donIncompletForfaitDeCinquantePoints() {
        assertEquals(50, new RecompenseDonIncomplet().calculerPoints(fiche(false), 0));
        assertEquals(50, new RecompenseDonIncomplet().calculerPoints(fiche(false), 100));
    }
}
