package iut.nantes.sae301.commun;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Une alerte de stock critique destinée à l'administrateur. */
public record NotificationDto(Long id, String message, LocalDateTime dateCreation, boolean lue, Long idJeu) {

    /** Date lisible pour la page d'administration : "15/12/2026 à 10h18". */
    public String dateTexte() {
        return dateCreation == null ? "" : dateCreation.format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH'h'mm"));
    }
}
