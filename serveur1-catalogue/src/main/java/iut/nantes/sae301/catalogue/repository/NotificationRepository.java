package iut.nantes.sae301.catalogue.repository;

import iut.nantes.sae301.catalogue.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Accès aux alertes de stock critique. */
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /** Les 30 alertes les plus récentes. */
    List<Notification> findTop30ByOrderByDateCreationDescIdDesc();

    long countByLueFalse();
}
