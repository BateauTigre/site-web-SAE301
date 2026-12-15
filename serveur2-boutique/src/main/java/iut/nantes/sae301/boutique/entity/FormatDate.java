package iut.nantes.sae301.boutique.entity;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Mise en forme des dates pour les pages JSP. La balise fmt:formatDate de la JSTL ne connaît
 * que java.util.Date, pas LocalDateTime : les entités exposent donc aussi un texte prêt à afficher.
 */
public final class FormatDate {

    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter JOUR_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH'h'mm");

    private FormatDate() {
    }

    public static String jour(LocalDateTime date) {
        return date == null ? "" : date.format(JOUR);
    }

    public static String jourHeure(LocalDateTime date) {
        return date == null ? "" : date.format(JOUR_HEURE);
    }
}
