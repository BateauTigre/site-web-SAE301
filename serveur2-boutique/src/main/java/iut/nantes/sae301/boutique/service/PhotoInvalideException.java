package iut.nantes.sae301.boutique.service;

/** Photo refusée (format, taille ou nombre) : le message est affiché à côté du champ. */
public class PhotoInvalideException extends RuntimeException {

    public PhotoInvalideException(String message) {
        super(message);
    }
}
