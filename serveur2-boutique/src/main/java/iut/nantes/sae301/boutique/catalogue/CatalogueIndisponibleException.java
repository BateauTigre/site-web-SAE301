package iut.nantes.sae301.boutique.catalogue;

/**
 * Le serveur 1 ne répond pas (arrêté, réseau coupé, délai dépassé) ou a eu une erreur interne.
 * Les pages l'interceptent pour afficher un message clair au lieu de planter
 * (diagramme d'activités "Consultation du catalogue").
 */
public class CatalogueIndisponibleException extends RuntimeException {

    public static final String MESSAGE = "Le catalogue est momentanément indisponible. Réessayez dans quelques instants.";

    public CatalogueIndisponibleException(Throwable cause) {
        super(MESSAGE, cause);
    }
}
