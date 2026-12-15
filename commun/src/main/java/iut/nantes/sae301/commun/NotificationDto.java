package iut.nantes.sae301.commun;

import java.time.LocalDateTime;

/** Une alerte de stock critique destinée à l'administrateur. */
public record NotificationDto(Long id, String message, LocalDateTime dateCreation, boolean lue, Long idJeu) {
}
