package iut.nantes.sae301.catalogue.service;

import iut.nantes.sae301.catalogue.entity.EtatJeu;
import iut.nantes.sae301.catalogue.entity.FormatJeu;
import iut.nantes.sae301.catalogue.entity.Jeu;
import iut.nantes.sae301.catalogue.exception.StockInsuffisantException;
import iut.nantes.sae301.catalogue.repository.JeuRepository;
import iut.nantes.sae301.catalogue.repository.NotificationRepository;
import iut.nantes.sae301.commun.LigneReservationDto;
import iut.nantes.sae301.commun.LigneReserveeDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Réservation atomique du stock avec de VRAIES transactions (pas de transaction de test englobante) :
 * stock suffisant, stock insuffisant, demandes concurrentes et petite montée en charge.
 * Chaque test crée ses propres jeux pour ne pas dépendre des autres tests.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class StockServiceTest {

    @Autowired
    private StockService stockService;

    @Autowired
    private JeuRepository jeuRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    private Jeu nouveauJeu(String titre, int stock) {
        return jeuRepository.save(new Jeu(titre, "test", 20.0, EtatJeu.NEUF, FormatJeu.CARTES, 8, 2, 4, 30,
                "test.svg", stock, LocalDate.now(), null));
    }

    private int stockDe(Jeu jeu) {
        return jeuRepository.findById(jeu.getIdJeu()).orElseThrow().getQuantiteStock();
    }

    @Test
    void stockSuffisantReserveEtRenvoieTitreEtPrix() {
        Jeu jeu = nouveauJeu("Test suffisant", 10);
        List<LigneReserveeDto> lignes = stockService.reserver(List.of(new LigneReservationDto(jeu.getIdJeu(), 3)));
        assertEquals(1, lignes.size());
        assertEquals("Test suffisant", lignes.get(0).titre());
        assertEquals(20.0, lignes.get(0).prixUnitaire());
        assertEquals(7, stockDe(jeu));
    }

    @Test
    void stockInsuffisantNeReserveRienDuTout() {
        Jeu disponible = nouveauJeu("Test dispo", 10);
        Jeu rare = nouveauJeu("Test rare", 1);
        StockInsuffisantException e = assertThrows(StockInsuffisantException.class, () -> stockService.reserver(List.of(
                new LigneReservationDto(disponible.getIdJeu(), 2),
                new LigneReservationDto(rare.getIdJeu(), 2))));
        assertEquals(1, e.getStocksDisponibles().get(rare.getIdJeu()));
        // ROLLBACK : le jeu disponible n'a pas été décrémenté non plus
        assertEquals(10, stockDe(disponible));
        assertEquals(1, stockDe(rare));
    }

    @Test
    void lignesDuMemeJeuAdditionnees() {
        Jeu jeu = nouveauJeu("Test doublon", 3);
        assertThrows(StockInsuffisantException.class, () -> stockService.reserver(List.of(
                new LigneReservationDto(jeu.getIdJeu(), 2), new LigneReservationDto(jeu.getIdJeu(), 2))));
        assertEquals(3, stockDe(jeu));
    }

    @Test
    void demandeInvalideRefusee() {
        assertThrows(IllegalArgumentException.class, () -> stockService.reserver(List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> stockService.reserver(List.of(new LigneReservationDto(1L, 0))));
    }

    @Test
    void liberationRemetEnStock() {
        Jeu jeu = nouveauJeu("Test libération", 5);
        stockService.reserver(List.of(new LigneReservationDto(jeu.getIdJeu(), 4)));
        stockService.liberer(List.of(new LigneReservationDto(jeu.getIdJeu(), 4)));
        assertEquals(5, stockDe(jeu));
    }

    @Test
    void passageSousLeSeuilCreeUneAlerte() {
        long avant = notificationRepository.count();
        Jeu jeu = nouveauJeu("Test alerte", 6);
        stockService.reserver(List.of(new LigneReservationDto(jeu.getIdJeu(), 3)));
        assertEquals(avant + 1, notificationRepository.count());
    }

    /**
     * Deux clients veulent chacun 4 exemplaires d'un jeu qui n'en a que 5, exactement en même temps.
     * Grâce au verrou FOR UPDATE, un seul réussit : jamais de stock négatif (pas de survente).
     */
    @Test
    void deuxDemandesConcurrentesUneSeuleReussit() throws Exception {
        Jeu jeu = nouveauJeu("Test concurrence", 5);
        CountDownLatch depart = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Callable<Boolean> demande = () -> {
            depart.await();
            try {
                stockService.reserver(List.of(new LigneReservationDto(jeu.getIdJeu(), 4)));
                return true;
            } catch (StockInsuffisantException e) {
                return false;
            }
        };
        Future<Boolean> client1 = executor.submit(demande);
        Future<Boolean> client2 = executor.submit(demande);
        depart.countDown(); // les deux partent en même temps
        boolean r1 = client1.get(20, TimeUnit.SECONDS);
        boolean r2 = client2.get(20, TimeUnit.SECONDS);
        executor.shutdown();

        assertTrue(r1 ^ r2, "exactement une des deux réservations doit réussir");
        assertEquals(1, stockDe(jeu));
    }

    /**
     * Petite montée en charge (R3.02) : 30 réservations d'un exemplaire lancées en parallèle
     * sur un jeu qui en a 20. On doit obtenir exactement 20 réussites et un stock à 0.
     * Le temps total est affiché dans la sortie des tests.
     */
    @Test
    void monteeEnChargeReservationsParalleles() throws Exception {
        Jeu jeu = nouveauJeu("Test charge", 20);
        int nbDemandes = 30;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        AtomicInteger reussites = new AtomicInteger();
        List<Future<?>> taches = new ArrayList<>();
        long debut = System.nanoTime();
        for (int i = 0; i < nbDemandes; i++) {
            taches.add(executor.submit(() -> {
                try {
                    stockService.reserver(List.of(new LigneReservationDto(jeu.getIdJeu(), 1)));
                    reussites.incrementAndGet();
                } catch (StockInsuffisantException e) {
                    // attendu pour les 10 dernières demandes
                }
            }));
        }
        for (Future<?> tache : taches) {
            tache.get(30, TimeUnit.SECONDS);
        }
        executor.shutdown();
        long dureeMs = (System.nanoTime() - debut) / 1_000_000;
        System.out.println("[PERF] " + nbDemandes + " réservations parallèles en " + dureeMs + " ms");

        assertEquals(20, reussites.get());
        assertEquals(0, stockDe(jeu));
    }
}
