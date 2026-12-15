package iut.nantes.sae301.boutique.entity;

import iut.nantes.sae301.boutique.panier.Panier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Règles de la commande : montants, points de fidélité, paliers de réduction et cycle de vie. */
class CommandeTest {

    private Client client() {
        return new Client("test@exemple.fr", "empreinte", true, "Test", "Camille", null, "1 rue A");
    }

    private Commande commandeDe(double prix, int quantite) {
        Commande commande = new Commande("CMD-TEST", client(), "1 rue A");
        commande.ajouterLigne(new LigneCommande(1L, "Jeu", prix, quantite));
        commande.calculerMontantTotal();
        return commande;
    }

    @Test
    void dixPointsParEuroEntierPaye() {
        Commande commande = commandeDe(34.99, 2); // 69,98 €
        assertEquals(69.98, commande.getMontantTotal(), 0.001);
        assertEquals(690, commande.calculerPointsGagnes());
    }

    @Test
    void palier2000PointsDonne10EurosDeReduction() {
        Commande commande = commandeDe(34.99, 2);
        assertEquals(10.0, commande.appliquerReductionPoints(2000));
        assertEquals(59.98, commande.getMontantTotal(), 0.001);
        assertEquals(2000, commande.getPointsUtilises());
        assertEquals(590, commande.calculerPointsGagnes(), "les points se calculent sur le montant payé");
    }

    @Test
    void palier5000PointsDonne40Euros() {
        Commande commande = commandeDe(50.0, 1);
        assertEquals(40.0, commande.appliquerReductionPoints(5000));
        assertEquals(10.0, commande.getMontantTotal(), 0.001);
    }

    @Test
    void reductionSuperieureAuMontantRefusee() {
        Commande commande = commandeDe(9.99, 1);
        assertThrows(IllegalArgumentException.class, () -> commande.appliquerReductionPoints(2000));
        assertThrows(IllegalArgumentException.class, () -> commande.appliquerReductionPoints(3000), "palier inconnu");
    }

    @Test
    void cycleDeVieDuStatut() {
        Commande commande = commandeDe(10, 1);
        assertEquals(StatutCommande.EN_COURS, commande.getStatut());
        assertThrows(IllegalStateException.class, () -> commande.changerStatut(StatutCommande.EXPEDIEE));
        commande.changerStatut(StatutCommande.PAYEE);
        assertThrows(IllegalStateException.class, () -> commande.changerStatut(StatutCommande.ANNULEE));
        assertThrows(IllegalStateException.class, () -> commande.appliquerReductionPoints(2000));
        commande.changerStatut(StatutCommande.EXPEDIEE);
    }

    @Test
    void validerPanierCopieTitresEtPrix() {
        Client client = client();
        Panier panier = new Panier();
        panier.ajouterJeu(19L, "Carcassonne", "NEUF", null, 34.99, 1);
        Commande commande = client.validerPanier(panier, "CMD-1");
        assertEquals(1, commande.getLignes().size());
        assertEquals("Carcassonne", commande.getLignes().get(0).getTitreJeu());
        assertEquals(34.99, commande.getMontantTotal(), 0.001);
        assertSame(client, commande.getClient());
    }
}
