package iut.nantes.sae301.boutique.service;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.commun.AlertesDto;
import iut.nantes.sae301.commun.JeuDto;
import iut.nantes.sae301.commun.JeuFormulaireDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Actions de l'administrateur sur le catalogue et le stock (diagramme : méthodes de la classe
 * Administrateur). Tout passe par l'API du serveur 1, propriétaire des jeux et des stocks.
 */
@Service
public class AdministrationService {

    @Autowired
    private CatalogueClient catalogueClient;

    public JeuDto reapprovisionner(Long idJeu, int quantite) {
        if (quantite <= 0 || quantite > 10000) {
            throw new IllegalArgumentException("La quantité doit être comprise entre 1 et 10 000.");
        }
        return catalogueClient.reapprovisionner(idJeu, quantite);
    }

    public JeuDto modifierPrix(Long idJeu, double prix) {
        if (prix <= 0 || prix > 10000) {
            throw new IllegalArgumentException("Le prix doit être compris entre 0,01 et 10 000 €.");
        }
        return catalogueClient.modifierPrix(idJeu, prix);
    }

    public AlertesDto modifierSeuilAlerte(int seuil) {
        if (seuil < 0 || seuil > 1000) {
            throw new IllegalArgumentException("Le seuil doit être compris entre 0 et 1000.");
        }
        return catalogueClient.modifierSeuilAlerte(seuil);
    }

    public JeuDto creerJeu(JeuFormulaireDto formulaire) {
        return catalogueClient.creerJeu(formulaire);
    }

    public JeuDto modifierJeu(Long idJeu, JeuFormulaireDto formulaire) {
        return catalogueClient.modifierJeu(idJeu, formulaire);
    }

    public void supprimerJeu(Long idJeu) {
        catalogueClient.supprimerJeu(idJeu);
    }
}
