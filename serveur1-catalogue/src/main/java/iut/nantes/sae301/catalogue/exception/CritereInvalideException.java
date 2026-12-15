package iut.nantes.sae301.catalogue.exception;

/** Levée quand un critère de recherche est invalide (réponse HTTP 400 avec le message). */
public class CritereInvalideException extends RuntimeException {

    public CritereInvalideException(String message) {
        super(message);
    }
}
