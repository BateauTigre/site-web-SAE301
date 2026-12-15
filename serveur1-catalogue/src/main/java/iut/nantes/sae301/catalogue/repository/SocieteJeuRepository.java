package iut.nantes.sae301.catalogue.repository;

import iut.nantes.sae301.catalogue.entity.SocieteJeu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Accès aux sociétés éditrices. */
public interface SocieteJeuRepository extends JpaRepository<SocieteJeu, Long> {

    List<SocieteJeu> findAllByOrderByNomAsc();
}
