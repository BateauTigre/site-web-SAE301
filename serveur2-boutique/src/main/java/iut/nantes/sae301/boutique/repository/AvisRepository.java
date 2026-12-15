package iut.nantes.sae301.boutique.repository;

import iut.nantes.sae301.boutique.entity.Avis;
import iut.nantes.sae301.boutique.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Accès aux avis des clients. */
public interface AvisRepository extends JpaRepository<Avis, Long> {

    List<Avis> findByIdJeuOrderByDateAvisDesc(Long idJeu);

    boolean existsByClientAndIdJeu(Client client, Long idJeu);

    /** Note moyenne d'un jeu (null s'il n'a aucun avis). Recalculée à chaque affichage. */
    @Query("select avg(a.note) from Avis a where a.idJeu = :idJeu")
    Double noteMoyenne(@Param("idJeu") Long idJeu);
}
