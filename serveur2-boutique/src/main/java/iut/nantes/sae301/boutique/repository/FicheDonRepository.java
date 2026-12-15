package iut.nantes.sae301.boutique.repository;

import iut.nantes.sae301.boutique.entity.Client;
import iut.nantes.sae301.boutique.entity.FicheDon;
import iut.nantes.sae301.boutique.entity.StatutDon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Accès aux fiches de don. */
public interface FicheDonRepository extends JpaRepository<FicheDon, Long> {

    List<FicheDon> findByClientOrderByDateDepotDesc(Client client);

    List<FicheDon> findAllByOrderByDateDepotDesc();

    long countByStatut(StatutDon statut);

    boolean existsByEtiquetteSuivi(String etiquetteSuivi);
}
