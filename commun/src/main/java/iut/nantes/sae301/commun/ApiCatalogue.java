package iut.nantes.sae301.commun;

/**
 * Constantes partagées par les deux serveurs pour parler de l'API du catalogue.
 */
public final class ApiCatalogue {

    /**
     * Nom de l'en-tête HTTP qui porte la clé partagée entre les deux serveurs.
     * Le serveur 1 refuse toute requête /api sans la bonne clé : seul le serveur 2 peut l'appeler.
     */
    public static final String ENTETE_CLE = "X-Cle-Api";

    private ApiCatalogue() {
        // classe de constantes : pas d'instance
    }
}
