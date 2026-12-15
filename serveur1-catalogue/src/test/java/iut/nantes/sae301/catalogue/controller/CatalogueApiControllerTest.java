package iut.nantes.sae301.catalogue.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de l'API REST avec MockMvc (requêtes HTTP simulées, sans vrai réseau),
 * sur les données du DataSeeder.
 */
@SpringBootTest
@AutoConfigureMockMvc
class CatalogueApiControllerTest {

    private static final String CLE = "X-Cle-Api";
    private static final String VALEUR = "sae301-cle-de-demo";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void sansCleLApiEstRefusee() throws Exception {
        mockMvc.perform(get("/api/jeux")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/jeux").header(CLE, "mauvaise")).andExpect(status().isUnauthorized());
    }

    @Test
    void rechercheAvecFiltresEtTri() throws Exception {
        mockMvc.perform(get("/api/jeux").header(CLE, VALEUR)
                        .param("joueursMin", "2").param("joueursMax", "2")
                        .param("etat", "NEUF").param("tri", "titre"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jeux", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.jeux[*].etat", everyItem(is("NEUF"))))
                .andExpect(jsonPath("$.categories", hasItem("Ambiance")));
    }

    @Test
    void critereInvalideDonneUn400AvecMessage() throws Exception {
        mockMvc.perform(get("/api/jeux").header(CLE, VALEUR).param("prixMin", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("prix")));
    }

    @Test
    void ficheDUnJeuAvecSesExtensions() throws Exception {
        mockMvc.perform(get("/api/jeux/19").header(CLE, VALEUR))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre", is("Carcassonne")))
                .andExpect(jsonPath("$.distinctions[0]", is("Spiel des Jahres 2001")))
                .andExpect(jsonPath("$.extensions[0].titre", containsString("Auberges")));
    }

    @Test
    void jeuInconnuDonneUn404() throws Exception {
        mockMvc.perform(get("/api/jeux/99999").header(CLE, VALEUR)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/jeux/abc").header(CLE, VALEUR)).andExpect(status().isBadRequest());
    }

    @Test
    void reservationImpossibleDonneUn409AvecLeStockDisponible() throws Exception {
        // Mastermind (id 15) est en rupture dans les données de démo
        mockMvc.perform(post("/api/stock/reservations").header(CLE, VALEUR)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lignes\":[{\"idJeu\":15,\"quantite\":1}]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.reussie", is(false)))
                .andExpect(jsonPath("$.stocksDisponibles['15']", is(0)));
    }

    @Test
    void corpsJsonIllisibleDonneUn400() throws Exception {
        mockMvc.perform(post("/api/stock/reservations").header(CLE, VALEUR)
                        .contentType(MediaType.APPLICATION_JSON).content("pas du json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void creationDUnJeuInvalideRefusee() throws Exception {
        mockMvc.perform(post("/api/jeux").header(CLE, VALEUR).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"\",\"prix\":-3}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("titre")));
    }

    @Test
    void seuilDAlerteModifiable() throws Exception {
        mockMvc.perform(post("/api/alertes/seuil").header(CLE, VALEUR).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seuil\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.seuil", is(3)));
        mockMvc.perform(post("/api/alertes/seuil").header(CLE, VALEUR).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"seuil\":-1}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/alertes/seuil").header(CLE, VALEUR).contentType(MediaType.APPLICATION_JSON)
                .content("{\"seuil\":5}"));
    }
}
