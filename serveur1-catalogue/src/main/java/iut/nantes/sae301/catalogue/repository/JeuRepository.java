package iut.nantes.sae301.catalogue.repository;

import iut.nantes.sae301.catalogue.entity.Jeu;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Accès aux jeux (base 1). Comme UserRepository du cours : Spring Data écrit les requêtes de base.
 * PATTERN fourni par Spring : Repository / DAO (JpaRepository).
 */
public interface JeuRepository extends JpaRepository<Jeu, Long> {

    /**
     * Tous les jeux avec leur société, leurs catégories, leurs distinctions et leur jeu de base,
     * chargés en UNE seule requête SQL (jointures "fetch") au lieu d'une requête par jeu (performance).
     */
    @Query("select distinct j from Jeu j left join fetch j.societe left join fetch j.categories "
            + "left join fetch j.distinctions left join fetch j.jeuDeBase")
    List<Jeu> findAllAvecDetails();

    /**
     * Lit un jeu en posant un VERROU sur sa ligne (SQL : SELECT ... FOR UPDATE).
     *
     * HORS COURS : @Lock(PESSIMISTIC_WRITE). Tant que la transaction qui a lu ce jeu n'est pas finie
     * (COMMIT ou ROLLBACK), une autre transaction qui veut lire le même jeu avec ce verrou ATTEND.
     * Deux clients ne peuvent donc jamais réserver en même temps le dernier exemplaire.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select j from Jeu j where j.idJeu = :id")
    Optional<Jeu> findByIdPourMiseAJour(@Param("id") Long id);

    List<Jeu> findByTitreAndEtat(String titre, iut.nantes.sae301.catalogue.entity.EtatJeu etat);
}
