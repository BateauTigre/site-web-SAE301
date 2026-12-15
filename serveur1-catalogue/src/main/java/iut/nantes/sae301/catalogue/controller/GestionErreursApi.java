package iut.nantes.sae301.catalogue.controller;

import iut.nantes.sae301.catalogue.exception.CritereInvalideException;
import iut.nantes.sae301.catalogue.exception.JeuIntrouvableException;
import iut.nantes.sae301.catalogue.exception.StockInsuffisantException;
import iut.nantes.sae301.commun.MessageErreurDto;
import iut.nantes.sae301.commun.ReservationReponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

/**
 * Transforme les exceptions de l'API en réponses JSON propres avec le bon code HTTP,
 * pour que le serveur 2 puisse afficher un message clair.
 *
 * HORS COURS : @RestControllerAdvice / @ExceptionHandler. Spring appelle la méthode correspondant
 * au type de l'exception levée par n'importe quel contrôleur.
 */
@RestControllerAdvice
public class GestionErreursApi {

    private static final Logger journal = LoggerFactory.getLogger(GestionErreursApi.class);

    @ExceptionHandler(JeuIntrouvableException.class)
    public ResponseEntity<MessageErreurDto> jeuIntrouvable(JeuIntrouvableException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MessageErreurDto(e.getMessage()));
    }

    @ExceptionHandler(StockInsuffisantException.class)
    public ResponseEntity<ReservationReponse> stockInsuffisant(StockInsuffisantException e) {
        ReservationReponse reponse = new ReservationReponse(false, e.getMessage(), List.of(), e.getStocksDisponibles());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(reponse);
    }

    @ExceptionHandler({CritereInvalideException.class, IllegalArgumentException.class})
    public ResponseEntity<MessageErreurDto> requeteInvalide(RuntimeException e) {
        return ResponseEntity.badRequest().body(new MessageErreurDto(e.getMessage()));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<MessageErreurDto> formatInvalide(Exception e) {
        return ResponseEntity.badRequest().body(new MessageErreurDto("Requête mal formée."));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<MessageErreurDto> adresseInconnue(NoResourceFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MessageErreurDto("Adresse inconnue."));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageErreurDto> erreurInattendue(Exception e) {
        journal.error("Erreur inattendue dans l'API du catalogue", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new MessageErreurDto("Erreur interne du serveur catalogue."));
    }
}
