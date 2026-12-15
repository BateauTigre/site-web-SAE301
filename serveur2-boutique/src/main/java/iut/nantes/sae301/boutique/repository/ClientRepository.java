package iut.nantes.sae301.boutique.repository;

import iut.nantes.sae301.boutique.entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

/** Accès aux clients uniquement. */
public interface ClientRepository extends JpaRepository<Client, Long> {
}
