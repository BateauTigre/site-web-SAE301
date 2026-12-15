package iut.nantes.sae301.boutique.service;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.boutique.entity.*;
import iut.nantes.sae301.boutique.formulaire.DonFormulaire;
import iut.nantes.sae301.boutique.repository.AdministrateurRepository;
import iut.nantes.sae301.boutique.repository.ClientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Circuit complet d'un don : dépôt, réception, validation (Strategy + Factory) ou refus. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Transactional
class ServiceDonTest {

    @MockitoBean
    private CatalogueClient catalogueClient;

    @Autowired
    private ServiceDon serviceDon;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private AdministrateurRepository administrateurRepository;

    private Client client;
    private Administrateur admin;

    @BeforeEach
    void preparer() {
        client = clientRepository.save(new Client("don-" + System.nanoTime() + "@exemple.fr", "x", true,
                "Test", "Léa", null, "1 rue A"));
        admin = administrateurRepository.save(new Administrateur("admin-" + System.nanoTime() + "@exemple.fr", "x"));
    }

    private FicheDon deposer(String complet) {
        DonFormulaire f = new DonFormulaire();
        f.setTitreJeu("Mysterium");
        f.setEtat("BON");
        f.setComplet(complet);
        f.setPiecesManquantes("non".equals(complet) ? "Une carte" : null);
        return serviceDon.deposer(client.getId(), f, List.of());
    }

    @Test
    void depotGenereUneEtiquetteEtLeStatutDepose() {
        FicheDon fiche = deposer("oui");
        assertEquals(StatutDon.DEPOSE, fiche.getStatut());
        assertTrue(fiche.getEtiquetteSuivi().startsWith("DON-"));
    }

    @Test
    void validationDUnDonCompletCrediteLesPoints() {
        FicheDon fiche = deposer("oui");
        assertNotNull(serviceDon.valider(fiche.getIdDon(), admin.getId(), true, 30.0), "pas encore réceptionné");
        assertNull(serviceDon.receptionner(fiche.getIdDon(), admin.getId()));
        assertNull(serviceDon.valider(fiche.getIdDon(), admin.getId(), true, 30.0));
        assertEquals(StatutDon.VALIDE, fiche.getStatut());
        assertEquals(150, fiche.getContrepartie());
        assertEquals(150, client.getPointsFidelite());
    }

    @Test
    void jeuFinalementIncompletDonneLeForfait() {
        FicheDon fiche = deposer("oui");
        serviceDon.receptionner(fiche.getIdDon(), admin.getId());
        assertNull(serviceDon.valider(fiche.getIdDon(), admin.getId(), false, null));
        assertEquals(50, client.getPointsFidelite());
    }

    @Test
    void refusSansContrepartie() {
        FicheDon fiche = deposer("non");
        serviceDon.receptionner(fiche.getIdDon(), admin.getId());
        assertNull(serviceDon.refuser(fiche.getIdDon(), admin.getId()));
        assertEquals(StatutDon.REFUSE, fiche.getStatut());
        assertEquals(0, client.getPointsFidelite());
        assertNotNull(serviceDon.receptionner(fiche.getIdDon(), admin.getId()), "statut final, plus de changement");
    }

    @Test
    void prixValideObligatoirePourUnDonComplet() {
        FicheDon fiche = deposer("oui");
        serviceDon.receptionner(fiche.getIdDon(), admin.getId());
        assertNotNull(serviceDon.valider(fiche.getIdDon(), admin.getId(), true, null));
        assertNotNull(serviceDon.valider(999999L, admin.getId(), true, 10.0), "fiche inconnue");
    }
}
