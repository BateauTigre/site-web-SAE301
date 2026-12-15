package iut.nantes.sae301.catalogue.exception;

/** Levée quand on demande un jeu qui n'existe pas (réponse HTTP 404). */
public class JeuIntrouvableException extends RuntimeException {

    public JeuIntrouvableException(Long idJeu) {
        super("Le jeu n°" + idJeu + " n'existe pas dans le catalogue.");
    }
}
