package iut.nantes.sae301.boutique.service;

import iut.nantes.sae301.boutique.entity.Avis;
import iut.nantes.sae301.boutique.entity.Client;
import iut.nantes.sae301.boutique.entity.StatutCommande;
import iut.nantes.sae301.boutique.repository.AvisRepository;
import iut.nantes.sae301.boutique.repository.ClientRepository;
import iut.nantes.sae301.boutique.repository.CommandeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Avis et notes sur 5 (amélioration mineure). Seuls les clients qui ont acheté le jeu
 * (commande payée ou expédiée) peuvent donner un avis, une seule fois par jeu.
 */
@Service
public class AvisService {

    /** Statuts qui donnent le droit de noter : le jeu a été payé. */
    public static final Set<StatutCommande> STATUTS_ACHAT = Set.of(StatutCommande.PAYEE, StatutCommande.EXPEDIEE);

    @Autowired
    private AvisRepository avisRepository;

    @Autowired
    private CommandeRepository commandeRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Transactional(readOnly = true)
    public List<Avis> avisDuJeu(Long idJeu) {
        List<Avis> avis = avisRepository.findByIdJeuOrderByDateAvisDesc(idJeu);
        avis.forEach(a -> a.getClient().getNomAffiche());
        return avis;
    }

    /** Note moyenne arrondie à 0,1 près, ou null si le jeu n'a pas d'avis. */
    @Transactional(readOnly = true)
    public Double noteMoyenne(Long idJeu) {
        Double moyenne = avisRepository.noteMoyenne(idJeu);
        return moyenne == null ? null : Math.round(moyenne * 10) / 10.0;
    }

    /** Vrai si ce client a acheté le jeu et n'a pas encore donné son avis. */
    @Transactional(readOnly = true)
    public boolean peutDonnerAvis(Long idClient, Long idJeu) {
        if (idClient == null) {
            return false;
        }
        Client client = clientRepository.findById(idClient).orElse(null);
        return client != null && commandeRepository.aAchete(client, idJeu, STATUTS_ACHAT)
                && !avisRepository.existsByClientAndIdJeu(client, idJeu);
    }

    /**
     * @return un message d'erreur, ou null si l'avis est publié
     */
    @Transactional
    public String publier(Long idClient, Long idJeu, Integer note, String commentaire) {
        if (note == null || note < Avis.NOTE_MIN || note > Avis.NOTE_MAX) {
            return "Choisissez une note de 1 à 5.";
        }
        if (commentaire != null && commentaire.length() > 1000) {
            return "Le commentaire ne doit pas dépasser 1000 caractères.";
        }
        if (!peutDonnerAvis(idClient, idJeu)) {
            return "Vous pouvez donner un avis seulement sur un jeu que vous avez acheté, une seule fois.";
        }
        Client client = clientRepository.findById(idClient).orElseThrow();
        String texte = commentaire == null || commentaire.isBlank() ? null : commentaire.trim();
        avisRepository.save(new Avis(client, idJeu, note, texte));
        return null;
    }
}
