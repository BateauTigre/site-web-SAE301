package iut.nantes.sae301.boutique.service;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.boutique.entity.Client;
import iut.nantes.sae301.boutique.entity.Commande;
import iut.nantes.sae301.boutique.entity.StatutCommande;
import iut.nantes.sae301.boutique.panier.Panier;
import iut.nantes.sae301.boutique.repository.ClientRepository;
import iut.nantes.sae301.commun.LigneReserveeDto;
import iut.nantes.sae301.commun.ReservationReponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * Passage de commande avec le serveur 1 SIMULÉ par Mockito (@MockitoBean) :
 * on décide nous-mêmes de ce que répond la réservation du stock.
 * @Transactional : chaque test est annulé à la fin, la base de démonstration reste intacte.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class CommandeServiceTest {

    @MockitoBean
    private CatalogueClient catalogueClient;

    @Autowired
    private CommandeService commandeService;

    @Autowired
    private ClientRepository clientRepository;

    private Client client;
    private Panier panier;

    @BeforeEach
    void preparer() {
        client = clientRepository.save(new Client("test-" + System.nanoTime() + "@exemple.fr", "x", true,
                "Test", "Camille", null, "1 rue A"));
        panier = new Panier();
        panier.ajouterJeu(19L, "Carcassonne", "NEUF", null, 34.99, 2, 10);
    }

    @Test
    void reservationReussieCreeUneCommandeEnCoursAvecLePrixDuServeur1() {
        when(catalogueClient.reserver(anyList())).thenReturn(new ReservationReponse(true, "ok",
                List.of(new LigneReserveeDto(19L, "Carcassonne", 32.00, 2, 8)), Map.of()));
        ResultatCommande resultat = commandeService.validerPanier(client.getId(), panier, 0, "2 rue B");
        assertTrue(resultat.reussie());
        Commande commande = resultat.commande();
        assertEquals(StatutCommande.EN_COURS, commande.getStatut());
        assertEquals(64.00, commande.getMontantTotal(), 0.001, "prix officiel renvoyé par le serveur 1");
        assertEquals("2 rue B", commande.getAdresseLivraison());
        verify(catalogueClient, times(1)).reserver(anyList());
    }

    @Test
    void stockInsuffisantAjusteLePanierEtExplique() {
        when(catalogueClient.reserver(anyList())).thenReturn(new ReservationReponse(false, "stock",
                List.of(), Map.of(19L, 1)));
        ResultatCommande resultat = commandeService.validerPanier(client.getId(), panier, 0, "2 rue B");
        assertFalse(resultat.reussie());
        assertTrue(resultat.panierModifie());
        assertTrue(resultat.message().contains("il ne reste que 1"));
        assertEquals(1, panier.quantiteDe(19L), "panier conservé, quantité ajustée");
    }

    @Test
    void palierSansAssezDePointsRefuseAvantToutAppel() {
        ResultatCommande resultat = commandeService.validerPanier(client.getId(), panier, 2000, "2 rue B");
        assertFalse(resultat.reussie());
        verifyNoInteractions(catalogueClient);
    }

    @Test
    void paiementRetireLesPointsUtilisesEtCrediteLesPointsGagnes() {
        client.ajouterPoints(2500);
        when(catalogueClient.reserver(anyList())).thenReturn(new ReservationReponse(true, "ok",
                List.of(new LigneReserveeDto(19L, "Carcassonne", 34.99, 2, 8)), Map.of()));
        Commande commande = commandeService.validerPanier(client.getId(), panier, 2000, "2 rue B").commande();
        assertEquals(59.98, commande.getMontantTotal(), 0.001);

        assertNull(commandeService.payer(commande.getNumero(), client.getId()));
        assertEquals(StatutCommande.PAYEE, commande.getStatut());
        assertEquals(600, commande.getPointsGagnes());
        assertEquals(2500 - 2000 + 600, client.getPointsFidelite());
        assertNotNull(commandeService.payer(commande.getNumero(), client.getId()), "pas de double paiement");
    }

    @Test
    void annulationRendLeStockAuServeur1() {
        when(catalogueClient.reserver(anyList())).thenReturn(new ReservationReponse(true, "ok",
                List.of(new LigneReserveeDto(19L, "Carcassonne", 34.99, 2, 8)), Map.of()));
        Commande commande = commandeService.validerPanier(client.getId(), panier, 0, "2 rue B").commande();
        assertNull(commandeService.annuler(commande.getNumero(), client.getId()));
        verify(catalogueClient).liberer(anyList());
        assertEquals(StatutCommande.ANNULEE, commande.getStatut());
    }

    @Test
    void unClientNeVoitPasLaCommandeDUnAutre() {
        when(catalogueClient.reserver(anyList())).thenReturn(new ReservationReponse(true, "ok",
                List.of(new LigneReserveeDto(19L, "Carcassonne", 34.99, 2, 8)), Map.of()));
        Commande commande = commandeService.validerPanier(client.getId(), panier, 0, "2 rue B").commande();
        Client autre = clientRepository.save(new Client("autre-" + System.nanoTime() + "@exemple.fr", "x", true,
                "Autre", "Client", null, "3 rue C"));
        assertTrue(commandeService.commandeDuClient(commande.getNumero(), autre.getId()).isEmpty());
        assertNotNull(commandeService.payer(commande.getNumero(), autre.getId()));
    }
}
