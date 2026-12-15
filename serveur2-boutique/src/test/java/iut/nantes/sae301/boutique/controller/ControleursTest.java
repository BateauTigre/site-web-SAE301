package iut.nantes.sae301.boutique.controller;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.boutique.catalogue.CatalogueIndisponibleException;
import iut.nantes.sae301.boutique.repository.UtilisateurRepository;
import iut.nantes.sae301.boutique.session.SessionUtilisateur;
import iut.nantes.sae301.commun.CatalogueReponse;
import iut.nantes.sae301.commun.JeuDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.ConnectException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Contrôleurs principaux avec MockMvc (requêtes HTTP simulées) ; le serveur 1 est remplacé par un mock.
 * MockMvc ne dessine pas les JSP : on vérifie la vue choisie, le modèle et les redirections.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ControleursTest {

    private static final String JETON = "jeton-de-test";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @MockitoBean
    private CatalogueClient catalogueClient;

    private final JeuDto azul = new JeuDto(47L, "Azul", "Tuiles", 39.99, "NEUF", "TUILES", 8, 2, 4, 40, "azul.svg",
            12, LocalDate.of(2017, 1, 1), 1L, "Plan B Games", List.of("Plateau"), List.of(), null, List.of());

    @BeforeEach
    void catalogueSimule() {
        when(catalogueClient.rechercher(any())).thenReturn(new CatalogueReponse(List.of(azul), List.of("Plateau"), List.of("TUILES"), 9.99, 39.99, 1, 18));
        when(catalogueClient.jeu(47L)).thenReturn(Optional.of(azul));
        when(catalogueClient.jeu(999L)).thenReturn(Optional.empty());
    }

    private MockHttpSession session(String login) {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(SessionUtilisateur.JETON_CSRF, JETON);
        if (login != null) {
            var u = utilisateurRepository.findByLogin(login).orElseThrow();
            session.setAttribute(SessionUtilisateur.ID, u.getId());
            session.setAttribute(SessionUtilisateur.ROLE, u.getRole());
        }
        return session;
    }

    @Test
    void accueilEtCatalogue() throws Exception {
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(view().name("accueil"))
                .andExpect(model().attribute("nouveautes", hasSize(1)));
        mockMvc.perform(get("/catalogue").param("etat", "NEUF").param("tri", "prix"))
                .andExpect(status().isOk()).andExpect(view().name("catalogue"))
                .andExpect(model().attribute("jeux", hasSize(1)));
    }

    @Test
    void filtreIncoherentAfficheUnMessageSansErreur() throws Exception {
        mockMvc.perform(get("/catalogue").param("joueursMin", "5").param("joueursMax", "2"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("messageFiltre", containsString("dépasse")));
    }

    @Test
    void lienInvalideOuJeuInconnuRedirigeAvecMessage() throws Exception {
        mockMvc.perform(get("/jeux/999")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/catalogue")).andExpect(flash().attributeExists("messageErreur"));
        mockMvc.perform(get("/jeux/abc")).andExpect(status().is3xxRedirection())
                .andExpect(flash().attributeExists("messageErreur"));
        mockMvc.perform(get("/page-qui-n-existe-pas")).andExpect(status().isNotFound()).andExpect(view().name("error"));
    }

    @Test
    void serveurCatalogueArreteDonneUnePageClaire() throws Exception {
        when(catalogueClient.rechercher(any())).thenThrow(new CatalogueIndisponibleException(new ConnectException()));
        mockMvc.perform(get("/catalogue")).andExpect(status().isServiceUnavailable()).andExpect(view().name("error"));
        mockMvc.perform(get("/")).andExpect(status().isOk()).andExpect(model().attributeExists("catalogueIndisponible"));
    }

    @Test
    void ajoutAuPanierDansLaSession() throws Exception {
        MockHttpSession session = session(null);
        mockMvc.perform(post("/panier/ajouter").session(session).param("_csrf", JETON).param("idJeu", "47").param("quantite", "2"))
                .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("messageSucces"));
        mockMvc.perform(post("/panier/ajouter").session(session).param("_csrf", JETON).param("idJeu", "47").param("quantite", "x"))
                .andExpect(flash().attributeExists("messageErreur"));
        org.junit.jupiter.api.Assertions.assertEquals(2, SessionUtilisateur.panier(session).quantiteDe(47L));
    }

    @Test
    void quantiteDuPanierLimiteeAuStockDuMagasin() throws Exception {
        MockHttpSession session = session(null); // Azul simulé : 12 exemplaires
        mockMvc.perform(post("/panier/ajouter").session(session).param("_csrf", JETON).param("idJeu", "47").param("quantite", "50"))
                .andExpect(flash().attributeExists("messageErreur"));
        org.junit.jupiter.api.Assertions.assertEquals(12, SessionUtilisateur.panier(session).quantiteDe(47L));
        mockMvc.perform(post("/panier/ajouter").session(session).param("_csrf", JETON).param("idJeu", "47"))
                .andExpect(flash().attribute("messageErreur", org.hamcrest.Matchers.containsString("déjà dans votre panier")));
        mockMvc.perform(post("/panier/modifier").session(session).param("_csrf", JETON).param("idJeu", "47").param("quantite", "13"))
                .andExpect(redirectedUrl("/panier")).andExpect(flash().attributeExists("messageErreur"));
        org.junit.jupiter.api.Assertions.assertEquals(12, SessionUtilisateur.panier(session).quantiteDe(47L));
    }

    @Test
    void catalogueDonneLesBornesDesCurseurs() throws Exception {
        mockMvc.perform(get("/catalogue").param("prixMin", "9").param("prixMax", "40"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("prixPlancher", 9))
                .andExpect(model().attribute("prixPlafond", 40))
                .andExpect(model().attribute("joueursPlafond", 18))
                // 9 € et 40 € sont les bornes : ce n'est pas un vrai filtre, les champs sont vidés
                .andExpect(model().attribute("recherche", hasProperty("prixMin", nullValue())))
                .andExpect(model().attribute("recherche", hasProperty("prixMax", nullValue())));
    }

    @Test
    void postSansJetonCsrfRefuse() throws Exception {
        MockHttpSession session = session(null);
        mockMvc.perform(post("/panier/ajouter").session(session).param("idJeu", "47"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
        org.junit.jupiter.api.Assertions.assertTrue(SessionUtilisateur.panier(session).estVide());
    }

    @Test
    void pagesClientEtAdminProtegees() throws Exception {
        mockMvc.perform(get("/compte")).andExpect(redirectedUrl("/connexion?retour=%2Fcompte"));
        mockMvc.perform(get("/commande/validation")).andExpect(redirectedUrlPattern("/connexion?retour=*"));
        mockMvc.perform(get("/admin").session(session("camille.martin@exemple.fr"))).andExpect(redirectedUrl("/"));
        mockMvc.perform(get("/compte").session(session("admin@ludotheque-sae301.fr"))).andExpect(redirectedUrl("/admin"));
        mockMvc.perform(get("/compte").session(session("camille.martin@exemple.fr")))
                .andExpect(status().isOk()).andExpect(view().name("compte"));
    }

    @Test
    void connexion() throws Exception {
        mockMvc.perform(post("/connexion").session(session(null)).param("_csrf", JETON)
                        .param("login", "camille.martin@exemple.fr").param("motDePasse", "mauvais"))
                .andExpect(status().isOk()).andExpect(view().name("connexion"))
                .andExpect(model().attribute("messageConnexion", containsString("incorrect")));
        mockMvc.perform(post("/connexion").session(session(null)).param("_csrf", JETON)
                        .param("login", "Camille.Martin@exemple.fr").param("motDePasse", "Client2026!").param("retour", "/panier"))
                .andExpect(redirectedUrl("/panier"));
        mockMvc.perform(post("/connexion").session(session(null)).param("_csrf", JETON)
                        .param("login", "camille.martin@exemple.fr").param("motDePasse", "Client2026!")
                        .param("retour", "//site-pirate.example"))
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void inscriptionInvalideReafficheLeFormulaire() throws Exception {
        mockMvc.perform(post("/inscription").session(session(null)).param("_csrf", JETON)
                        .param("email", "camille.martin@exemple.fr").param("motDePasse", "Secret2026")
                        .param("confirmation", "Secret2026").param("nom", "X").param("prenom", "Y").param("adresse", "Z"))
                .andExpect(status().isOk()).andExpect(view().name("inscription"))
                .andExpect(model().attribute("erreurs", hasKey("email")))
                .andExpect(model().attribute("erreurs", hasKey("consentement")));
    }

    @Test
    void suppressionParGetImpossible() throws Exception {
        mockMvc.perform(get("/admin/jeux/47/suppression").session(session("admin@ludotheque-sae301.fr")))
                .andExpect(status().is3xxRedirection()).andExpect(flash().attributeExists("messageErreur"));
    }
}
