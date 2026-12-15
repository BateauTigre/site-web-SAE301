package iut.nantes.sae301.catalogue.repository;

import iut.nantes.sae301.catalogue.entity.Distinction;
import org.springframework.data.jpa.repository.JpaRepository;

/** Accès aux distinctions (prix obtenus par les jeux). */
public interface DistinctionRepository extends JpaRepository<Distinction, Long> {
}
