package iut.nantes.sae301.boutique.formulaire;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Validation côté serveur des formulaires (le navigateur ne suffit jamais). */
class FormulairesTest {

    private InscriptionFormulaire inscriptionValide() {
        InscriptionFormulaire f = new InscriptionFormulaire();
        f.setEmail("ines@exemple.fr");
        f.setMotDePasse("Secret2026");
        f.setConfirmation("Secret2026");
        f.setNom("Durand");
        f.setPrenom("Inès");
        f.setAdresse("1 rue Test");
        f.setConsentement("oui");
        return f;
    }

    @Test
    void inscriptionValideSansErreur() {
        assertTrue(inscriptionValide().valider().isEmpty());
    }

    @Test
    void inscriptionChaqueChampEnErreurASonMessage() {
        InscriptionFormulaire f = inscriptionValide();
        f.setEmail("pas-un-email");
        f.setMotDePasse("abcdefgh");
        f.setConfirmation("autre");
        f.setTelephone("<script>");
        f.setConsentement(null);
        Map<String, String> erreurs = f.valider();
        assertTrue(erreurs.keySet().containsAll(List.of("email", "motDePasse", "confirmation", "telephone", "consentement")));
    }

    @Test
    void rechercheIncoherenteExpliquee() {
        RechercheFormulaire r = new RechercheFormulaire();
        r.setJoueursMin("5");
        r.setJoueursMax("2");
        assertNotNull(r.valider());
        r.setJoueursMax("abc");
        assertNotNull(r.valider());
        r.setJoueursMax("6");
        r.setPrixMin("30");
        r.setPrixMax("10");
        assertNotNull(r.valider());
        r.setPrixMax("40,5");
        r.setEtat(List.of("NEUF", "OCCASION"));
        r.setTri("prix");
        assertNull(r.valider(), "virgule décimale acceptée");
        r.setTri("drop table");
        assertNotNull(r.valider());
    }

    @Test
    void donIncompletExigeLesPiecesManquantes() {
        DonFormulaire d = new DonFormulaire();
        d.setTitreJeu("Mysterium");
        d.setEtat("BON");
        d.setComplet("non");
        assertTrue(d.valider().containsKey("piecesManquantes"));
        d.setPiecesManquantes("Une carte");
        d.setPrixAchat("-3");
        assertTrue(d.valider().containsKey("prixAchat"));
        d.setPrixAchat("29,90");
        assertTrue(d.valider().isEmpty());
        d.setEtat("NEUF_INCONNU");
        assertTrue(d.valider().containsKey("etat"));
    }

    @Test
    void valeursEgalesAuxBornesNeFiltrentPas() {
        RechercheFormulaire recherche = new RechercheFormulaire();
        recherche.setPrixMin("4");
        recherche.setPrixMax("60");
        recherche.setJoueursMin("2");
        recherche.setJoueursMax("18");
        recherche.ignorerBornes(4, 60, 1, 18);
        assertNull(recherche.getPrixMin());
        assertNull(recherche.getPrixMax());
        assertEquals("2", recherche.getJoueursMin(), "2 joueurs minimum est un vrai filtre");
        assertNull(recherche.getJoueursMax());
    }
}
