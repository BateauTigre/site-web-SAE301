package iut.nantes.sae301.boutique.panier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests unitaires du panier de session (aucun Spring, aucune base). */
class PanierTest {

    @Test
    void ajouterUnJeuDejaPresentAugmenteLaQuantite() {
        Panier panier = new Panier();
        panier.ajouterJeu(1L, "Azul", "NEUF", "azul.svg", 39.99, 1);
        panier.ajouterJeu(1L, "Azul", "NEUF", "azul.svg", 39.99, 2);
        assertEquals(1, panier.getLignes().size());
        assertEquals(3, panier.quantiteDe(1L));
        assertEquals(3, panier.getNombreArticles());
    }

    @Test
    void totalArrondiAuCentime() {
        Panier panier = new Panier();
        panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, 2);
        panier.ajouterJeu(2L, "Skyjo", "NEUF", null, 14.99, 1);
        assertEquals(94.97, panier.calculerTotal(), 0.001);
    }

    @Test
    void quantiteZeroRetireLaLigne() {
        Panier panier = new Panier();
        panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, 2);
        panier.modifierQuantite(1L, 0);
        assertTrue(panier.estVide());
    }

    @Test
    void quantitesInvalidesRefusees() {
        Panier panier = new Panier();
        assertThrows(IllegalArgumentException.class, () -> panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, 0));
        assertThrows(IllegalArgumentException.class,
                () -> panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, Panier.QUANTITE_MAX_PAR_JEU + 1));
        panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, 1);
        assertThrows(IllegalArgumentException.class, () -> panier.modifierQuantite(1L, -1));
    }

    @Test
    void viderEtMettreAJourLePrix() {
        Panier panier = new Panier();
        panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, 1);
        panier.mettreAJourPrix(1L, 35.0);
        assertEquals(35.0, panier.calculerTotal(), 0.001);
        panier.vider();
        assertTrue(panier.estVide());
        assertEquals(0, panier.calculerTotal(), 0.001);
    }
}
