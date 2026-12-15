package iut.nantes.sae301.boutique.repository;

import iut.nantes.sae301.boutique.entity.*;
import iut.nantes.sae301.boutique.service.AvisService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Requêtes JPA sur une base H2 en mémoire vide (chaque test est annulé à la fin).
 * On garde une URL H2 classique (comme application.properties) plutôt que la base "embarquée"
 * créée par défaut par @DataJpaTest : avec celle-ci, H2 2.4 rejette la contrainte CHECK que
 * Hibernate génère pour l'héritage SINGLE_TABLE (Client / Administrateur).
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:test-repositories")
class RepositoriesTest {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private AdministrateurRepository administrateurRepository;

    @Autowired
    private CommandeRepository commandeRepository;

    @Autowired
    private LigneCommandeRepository ligneCommandeRepository;

    @Autowired
    private AvisRepository avisRepository;

    private Client client(String login) {
        return clientRepository.save(new Client(login, "x", true, "Nom", "Prénom", null, "1 rue A"));
    }

    private Commande commande(Client client, String numero, StatutCommande statut, long idJeu, int quantite) {
        Commande commande = new Commande(numero, client, "1 rue A");
        commande.ajouterLigne(new LigneCommande(idJeu, "Jeu " + idJeu, 10.0, quantite));
        commande.calculerMontantTotal();
        if (statut != StatutCommande.EN_COURS) {
            commande.changerStatut(StatutCommande.PAYEE);
        }
        if (statut == StatutCommande.EXPEDIEE) {
            commande.changerStatut(StatutCommande.EXPEDIEE);
        }
        return commandeRepository.save(commande);
    }

    @Test
    void heritageClientAdministrateurDansUneSeuleTable() {
        client("c@exemple.fr");
        administrateurRepository.save(new Administrateur("a@exemple.fr", "x"));
        assertEquals("CLIENT", utilisateurRepository.findByLogin("c@exemple.fr").orElseThrow().getRole());
        assertEquals("ADMIN", utilisateurRepository.findByLogin("a@exemple.fr").orElseThrow().getRole());
        assertTrue(utilisateurRepository.existsByLogin("a@exemple.fr"));
        assertFalse(utilisateurRepository.existsByLogin("inconnu@exemple.fr"));
    }

    @Test
    void aAcheteSeulementPourUneCommandePayee() {
        Client client = client("c@exemple.fr");
        commande(client, "CMD-1", StatutCommande.EN_COURS, 19L, 1);
        assertFalse(commandeRepository.aAchete(client, 19L, AvisService.STATUTS_ACHAT), "non payée : pas d'avis");
        commande(client, "CMD-2", StatutCommande.PAYEE, 19L, 1);
        assertTrue(commandeRepository.aAchete(client, 19L, AvisService.STATUTS_ACHAT));
        assertFalse(commandeRepository.aAchete(client, 20L, AvisService.STATUTS_ACHAT));
    }

    @Test
    void ventesParJeuTriees() {
        Client client = client("c@exemple.fr");
        commande(client, "CMD-1", StatutCommande.PAYEE, 1L, 1);
        commande(client, "CMD-2", StatutCommande.EXPEDIEE, 2L, 3);
        commande(client, "CMD-3", StatutCommande.EN_COURS, 3L, 9);
        List<Object[]> ventes = ligneCommandeRepository.ventesParJeu(AvisService.STATUTS_ACHAT);
        assertEquals(2, ventes.size(), "la commande non payée ne compte pas");
        assertEquals(2L, ventes.get(0)[0]);
        assertEquals(3L, ((Number) ventes.get(0)[2]).longValue());
    }

    @Test
    void noteMoyenneRecalculee() {
        Client a = client("a@exemple.fr");
        Client b = client("b@exemple.fr");
        assertNull(avisRepository.noteMoyenne(47L));
        avisRepository.save(new Avis(a, 47L, 5, null));
        avisRepository.save(new Avis(b, 47L, 2, "Bof"));
        assertEquals(3.5, avisRepository.noteMoyenne(47L), 0.001);
        assertTrue(avisRepository.existsByClientAndIdJeu(a, 47L));
    }
}
