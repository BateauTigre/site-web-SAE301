package iut.nantes.sae301.boutique.catalogue;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Serveur 1 arrêté : le client REST doit lever CatalogueIndisponibleException (message clair),
 * jamais une erreur technique brute. Le port 1 n'a aucun serveur : la connexion est refusée.
 */
class CatalogueClientTest {

    @Test
    void serveurCatalogueArreteDonneUneExceptionClaire() {
        CatalogueClient client = new CatalogueClient("http://localhost:1", "cle", 500, 500);
        CatalogueIndisponibleException e = assertThrows(CatalogueIndisponibleException.class, client::referentiel);
        assertEquals(CatalogueIndisponibleException.MESSAGE, e.getMessage());
        assertThrows(CatalogueIndisponibleException.class, () -> client.jeu(1L));
    }
}
