package iut.nantes.sae301.boutique.repository;

import iut.nantes.sae301.boutique.entity.Administrateur;
import org.springframework.data.jpa.repository.JpaRepository;

/** Accès aux administrateurs uniquement. */
public interface AdministrateurRepository extends JpaRepository<Administrateur, Long> {
}
