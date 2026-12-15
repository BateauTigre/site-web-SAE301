package iut.nantes.sae301.boutique.repository;

import iut.nantes.sae301.boutique.entity.Client;
import iut.nantes.sae301.boutique.entity.Commande;
import iut.nantes.sae301.boutique.entity.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Accès aux commandes. Les requêtes JPQL utilisent des PARAMÈTRES (:statuts, :debut...) :
 * jamais de concaténation de texte, donc pas d'injection SQL possible (CM5).
 */
public interface CommandeRepository extends JpaRepository<Commande, Long> {

    Optional<Commande> findByNumero(String numero);

    List<Commande> findByClientOrderByDateCommandeDesc(Client client);

    List<Commande> findAllByOrderByDateCommandeDesc();

    List<Commande> findByStatutInAndDateCommandeBetween(Collection<StatutCommande> statuts,
                                                        LocalDateTime debut, LocalDateTime fin);

    long countByStatut(StatutCommande statut);

    /** Vrai si le client a une commande payée ou expédiée contenant ce jeu (droit de laisser un avis). */
    @Query("select count(l) > 0 from LigneCommande l where l.idJeu = :idJeu and l.commande.client = :client "
            + "and l.commande.statut in :statuts")
    boolean aAchete(@Param("client") Client client, @Param("idJeu") Long idJeu,
                    @Param("statuts") Collection<StatutCommande> statuts);
}
