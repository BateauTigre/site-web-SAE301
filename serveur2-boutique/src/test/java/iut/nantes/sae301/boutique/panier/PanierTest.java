package iut.nantes.sae301.boutique.panier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests unitaires du panier de session (aucun Spring, aucune base). */
class PanierTest {

    @Test
    void ajouterUnJeuDejaPresentAugmenteLaQuantite() {
        Panier panier = new Panier();
        panier.ajouterJeu(1L, "Azul", "NEUF", "azul.svg", 39.99, 1, 10);
        panier.ajouterJeu(1L, "Azul", "NEUF", "azul.svg", 39.99, 2, 10);
        assertEquals(1, panier.getLignes().size());
        assertEquals(3, panier.quantiteDe(1L));
        assertEquals(3, panier.getNombreArticles());
    }

    @Test
    void totalArrondiAuCentime() {
        Panier panier = new Panier();
        panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, 2, 10);
        panier.ajouterJeu(2L, "Skyjo", "NEUF", null, 14.99, 1, 10);
        assertEquals(94.97, panier.calculerTotal(), 0.001);
    }

    @Test
    void quantiteZeroRetireLaLigne() {
        Panier panier = new Panier();
        panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, 2, 10);
        panier.modifierQuantite(1L, 0);
        assertTrue(panier.estVide());
    }

    @Test
    void quantitesInvalidesRefusees() {
        Panier panier = new Panier();
        assertThrows(IllegalArgumentException.class, () -> panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, 0, 10));
        assertThrows(IllegalArgumentException.class,
                () -> panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, 11, 10), "plus que le stock");
        panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, 1, 10);
        assertThrows(IllegalArgumentException.class, () -> panier.modifierQuantite(1L, -1));
    }

    @Test
    void viderEtMettreAJourLePrix() {
        Panier panier = new Panier();
        panier.ajouterJeu(1L, "Azul", "NEUF", null, 39.99, 1, 10);
        panier.mettreAJourPrix(1L, 35.0);
        assertEquals(35.0, panier.calculerTotal(), 0.001);
        panier.vider();
        assertTrue(panier.estVide());
        assertEquals(0, panier.calculerTotal(), 0.001);
    }

    @Test
    void jamaisPlusQueLeStockDuMagasin() {
        Panier panier = new Panier();
        // Jeu d'occasion en un seul exemplaire
        panier.ajouterJeu(5L, "Catan", "OCCASION", null, 27.0, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> panier.ajouterJeu(5L, "Catan", "OCCASION", null, 27.0, 1, 1));
        assertThrows(IllegalArgumentException.class, () -> panier.modifierQuantite(5L, 2));
        assertEquals(1, panier.quantiteDe(5L));
        assertEquals(1, panier.getLignes().get(0).getQuantiteMax());
        // Jeu neuf avec 3 exemplaires : on peut monter jusqu'à 3, pas 4
        panier.ajouterJeu(6L, "Dr Maboule", "NEUF", null, 24.99, 2, 3);
        panier.modifierQuantite(6L, 3);
        assertThrows(IllegalArgumentException.class, () -> panier.modifierQuantite(6L, 4));
        assertEquals(3, panier.quantiteDe(6L));
    }

    @Test
    void stockQuiBaisseReduitLePanier() {
        Panier panier = new Panier();
        panier.ajouterJeu(6L, "Dr Maboule", "NEUF", null, 24.99, 3, 3);
        assertFalse(panier.mettreAJourStock(6L, 5), "stock suffisant : rien ne change");
        assertTrue(panier.mettreAJourStock(6L, 2));
        assertEquals(2, panier.quantiteDe(6L));
        assertTrue(panier.mettreAJourStock(6L, 0));
        assertTrue(panier.estVide(), "plus de stock : la ligne disparaît");
    }
}
