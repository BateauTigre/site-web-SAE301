package iut.nantes.sae301.boutique.repository;

import iut.nantes.sae301.boutique.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Accès aux utilisateurs (clients et administrateurs). Requêtes dérivées du nom de méthode. */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByLogin(String login);

    boolean existsByLogin(String login);
}
