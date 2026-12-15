package iut.nantes.sae301.catalogue.repository;

import iut.nantes.sae301.catalogue.entity.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test JPA sur une base H2 de test (vide, recréée pour la classe ; chaque test est annulé à la fin).
 * @DataJpaTest ne démarre que la partie base de données de Spring (pas le web, pas le DataSeeder).
 */
@DataJpaTest
class JeuRepositoryTest {

    @Autowired
    private JeuRepository jeuRepository;

    @Autowired
    private CategorieRepository categorieRepository;

    @Autowired
    private SocieteJeuRepository societeJeuRepository;

    @Autowired
    private DistinctionRepository distinctionRepository;

    private Jeu enregistrerCatan() {
        Categorie plateau = categorieRepository.save(new Categorie("Plateau"));
        SocieteJeu kosmos = societeJeuRepository.save(new SocieteJeu("Kosmos"));
        Distinction sdj = distinctionRepository.save(new Distinction("Spiel des Jahres", 1995));
        Jeu catan = new Jeu("Catan", "desc", 44.99, EtatJeu.NEUF, FormatJeu.TUILES, 10, 3, 4, 75,
                "catan.svg", 8, LocalDate.of(1995, 1, 1), kosmos);
        catan.ajouterCategorie(plateau);
        catan.ajouterDistinction(sdj);
        return jeuRepository.save(catan);
    }

    @Test
    void enregistrerEtRelireUnJeuAvecSesAssociations() {
        Jeu catan = enregistrerCatan();
        Jeu relu = jeuRepository.findById(catan.getIdJeu()).orElseThrow();
        assertEquals("Catan", relu.getTitre());
        assertEquals("Kosmos", relu.getSociete().getNom());
        assertEquals(1, relu.getCategories().size());
        assertEquals("Spiel des Jahres 1995", relu.getDistinctions().iterator().next().getLibelle());
    }

    @Test
    void findAllAvecDetailsRenvoieChaqueJeuUneSeuleFois() {
        enregistrerCatan();
        List<Jeu> jeux = jeuRepository.findAllAvecDetails();
        assertEquals(1, jeux.size());
    }

    @Test
    void findByIdPourMiseAJourRenvoieLeJeu() {
        Jeu catan = enregistrerCatan();
        assertTrue(jeuRepository.findByIdPourMiseAJour(catan.getIdJeu()).isPresent());
        assertTrue(jeuRepository.findByIdPourMiseAJour(9999L).isEmpty());
    }

    @Test
    void requetesDerivees() {
        enregistrerCatan();
        assertEquals(1, jeuRepository.findByTitreAndEtat("Catan", EtatJeu.NEUF).size());
        assertTrue(jeuRepository.findByTitreAndEtat("Catan", EtatJeu.OCCASION).isEmpty());
        assertTrue(categorieRepository.findByLibelle("Plateau").isPresent());
    }
}
