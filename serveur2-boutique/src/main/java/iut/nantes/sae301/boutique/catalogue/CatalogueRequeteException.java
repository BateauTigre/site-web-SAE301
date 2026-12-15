package iut.nantes.sae301.boutique.catalogue;

/**
 * Le serveur 1 a refusé la requête (critère invalide, donnée incorrecte, jeu inconnu...).
 * Le message vient du serveur 1 et peut être montré à l'utilisateur.
 */
public class CatalogueRequeteException extends RuntimeException {

    private final int statut;

    public CatalogueRequeteException(String message, int statut) {
        super(message);
        this.statut = statut;
    }

    public int getStatut() {
        return statut;
    }
}
