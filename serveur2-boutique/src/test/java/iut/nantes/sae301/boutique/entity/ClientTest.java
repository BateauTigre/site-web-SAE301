package iut.nantes.sae301.boutique.entity;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

/** Points de fidélité, connexion et droit à l'oubli du client. */
class ClientTest {

    private final BCryptPasswordEncoder encodeur = new BCryptPasswordEncoder();

    private Client client() {
        return new Client("camille@exemple.fr", encodeur.encode("Secret2026"), true, "Martin", "Camille",
                "0612345678", "12 rue de la Fosse");
    }

    @Test
    void lesPointsDepensesSontRetires() {
        Client client = client();
        client.ajouterPoints(2500);
        client.utiliserPoints(2000);
        assertEquals(500, client.getPointsFidelite());
    }

    @Test
    void soldeInsuffisantOuNegatifRefuse() {
        Client client = client();
        client.ajouterPoints(100);
        assertThrows(IllegalStateException.class, () -> client.utiliserPoints(2000));
        assertThrows(IllegalArgumentException.class, () -> client.ajouterPoints(-5));
        assertEquals(100, client.getPointsFidelite());
    }

    @Test
    void seConnecterVerifieLEmpreinteBCrypt() {
        Client client = client();
        assertTrue(client.seConnecter("Secret2026", encodeur));
        assertFalse(client.seConnecter("mauvais", encodeur));
    }

    @Test
    void anonymiserEffaceLesDonneesPersonnelles() {
        Client client = client();
        Commande commande = new Commande("CMD-1", client, "12 rue de la Fosse");
        client.getCommandes().add(commande);
        client.ajouterPoints(300);
        client.anonymiser(encodeur.encode("aleatoire"));

        assertTrue(client.isAnonymise());
        assertNull(client.getPrenom());
        assertNull(client.getTelephone());
        assertNull(client.getAdresseLivraison());
        assertEquals(0, client.getPointsFidelite());
        assertTrue(client.getLogin().endsWith("@supprime.invalid"));
        assertFalse(client.seConnecter("Secret2026", encodeur));
        assertNull(commande.getAdresseLivraison(), "la commande reste mais sans adresse");
    }
}
