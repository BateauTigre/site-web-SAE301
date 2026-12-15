package iut.nantes.sae301.commun;

import java.util.List;

/** Seuil d'alerte actuel et dernières alertes de stock critique. */
public record AlertesDto(Integer seuil, List<NotificationDto> notifications) {
}
