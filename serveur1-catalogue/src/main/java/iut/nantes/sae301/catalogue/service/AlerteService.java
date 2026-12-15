package iut.nantes.sae301.catalogue.service;

import iut.nantes.sae301.catalogue.entity.Notification;
import iut.nantes.sae301.catalogue.observateur.AlerteStockCritique;
import iut.nantes.sae301.catalogue.repository.NotificationRepository;
import iut.nantes.sae301.commun.AlertesDto;
import iut.nantes.sae301.commun.NotificationDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/** Consultation des alertes de stock critique et réglage du seuil (administration). */
@Service
public class AlerteService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AlerteStockCritique alerteStockCritique;

    @Transactional(readOnly = true)
    public AlertesDto alertes() {
        List<NotificationDto> notifications = new ArrayList<>();
        for (Notification n : notificationRepository.findTop30ByOrderByDateCreationDescIdDesc()) {
            notifications.add(new NotificationDto(n.getId(), n.getMessage(), n.getDateCreation(), n.isLue(), n.getIdJeu()));
        }
        return new AlertesDto(alerteStockCritique.getSeuil(), notifications);
    }

    public void modifierSeuil(Integer seuil) {
        if (seuil == null) {
            throw new IllegalArgumentException("Le seuil est obligatoire.");
        }
        if (seuil > 1000) {
            throw new IllegalArgumentException("Le seuil ne peut pas dépasser 1000.");
        }
        alerteStockCritique.modifierSeuil(seuil);
    }

    @Transactional
    public void marquerLue(Long id) {
        notificationRepository.findById(id).ifPresent(Notification::marquerLue);
    }
}
