package iut.nantes.sae301.boutique.service;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.boutique.formulaire.RechercheFormulaire;
import iut.nantes.sae301.boutique.repository.LigneCommandeRepository;
import iut.nantes.sae301.commun.JeuDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contenu de la page d'accueil : nouveautés et tendances (besoin "page d'accueil" du dossier).
 * UN SEUL appel au serveur 1 (tout le catalogue trié par date), puis tri en mémoire.
 */
@Service
public class VitrineService {

    public static final int NOMBRE_PAR_RUBRIQUE = 4;

    @Autowired
    private CatalogueClient catalogueClient;

    @Autowired
    private LigneCommandeRepository ligneCommandeRepository;

    /** Contenu calculé de l'accueil. */
    public record Vitrine(List<JeuDto> nouveautes, List<JeuDto> tendances) {
    }

    @Transactional(readOnly = true)
    public Vitrine vitrine() {
        RechercheFormulaire tous = new RechercheFormulaire();
        tous.setTri("date");
        List<JeuDto> jeux = catalogueClient.rechercher(tous).jeux();

        // Nouveautés : les jeux neufs disponibles les plus récents.
        List<JeuDto> nouveautes = new ArrayList<>();
        for (JeuDto jeu : jeux) {
            if (nouveautes.size() < NOMBRE_PAR_RUBRIQUE && "NEUF".equals(jeu.etat()) && !jeu.enRupture()) {
                nouveautes.add(jeu);
            }
        }

        // Tendances : les plus vendus (base 2), complétés par les jeux primés s'il en manque.
        Map<Long, JeuDto> parId = new HashMap<>();
        for (JeuDto jeu : jeux) {
            parId.put(jeu.idJeu(), jeu);
        }
        List<JeuDto> tendances = new ArrayList<>();
        for (Object[] vente : ligneCommandeRepository.ventesParJeu(AvisService.STATUTS_ACHAT)) {
            JeuDto jeu = parId.get((Long) vente[0]);
            if (jeu != null && !jeu.enRupture() && !nouveautes.contains(jeu) && tendances.size() < NOMBRE_PAR_RUBRIQUE) {
                tendances.add(jeu);
            }
        }
        for (JeuDto jeu : jeux) {
            if (tendances.size() < NOMBRE_PAR_RUBRIQUE && !jeu.distinctions().isEmpty() && !jeu.enRupture()
                    && !tendances.contains(jeu) && !nouveautes.contains(jeu)) {
                tendances.add(jeu);
            }
        }
        return new Vitrine(nouveautes, tendances);
    }
}
