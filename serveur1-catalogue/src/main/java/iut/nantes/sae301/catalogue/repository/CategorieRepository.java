package iut.nantes.sae301.catalogue.repository;

import iut.nantes.sae301.catalogue.entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Accès aux catégories (thématiques). Requêtes dérivées du nom de la méthode (Spring Data). */
public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    Optional<Categorie> findByLibelle(String libelle);

    List<Categorie> findAllByOrderByLibelleAsc();
}
