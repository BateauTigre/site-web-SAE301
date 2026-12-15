package iut.nantes.sae301.boutique.repository;

import iut.nantes.sae301.boutique.entity.LigneCommande;
import iut.nantes.sae301.boutique.entity.StatutCommande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

/** Accès aux lignes de commande (statistiques de ventes). */
public interface LigneCommandeRepository extends JpaRepository<LigneCommande, Long> {

    /**
     * Quantités vendues par jeu, du plus vendu au moins vendu.
     * Chaque élément est un tableau [idJeu, titreJeu, quantité totale].
     */
    @Query("select l.idJeu, l.titreJeu, sum(l.quantite) from LigneCommande l "
            + "where l.commande.statut in :statuts group by l.idJeu, l.titreJeu order by sum(l.quantite) desc")
    List<Object[]> ventesParJeu(@Param("statuts") Collection<StatutCommande> statuts);
}
