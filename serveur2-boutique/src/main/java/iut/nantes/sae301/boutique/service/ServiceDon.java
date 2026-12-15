package iut.nantes.sae301.boutique.service;

import iut.nantes.sae301.boutique.entity.*;
import iut.nantes.sae301.boutique.formulaire.DonFormulaire;
import iut.nantes.sae301.boutique.formulaire.Saisie;
import iut.nantes.sae301.boutique.recompense.RecompenseFactory;
import iut.nantes.sae301.boutique.recompense.StrategieRecompense;
import iut.nantes.sae301.boutique.repository.AdministrateurRepository;
import iut.nantes.sae301.boutique.repository.ClientRepository;
import iut.nantes.sae301.boutique.repository.FicheDonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Circuit des dons (besoin FI) : dépôt de la fiche par le client, réception par l'administrateur,
 * puis validation (points crédités) ou refus.
 *
 * PATTERN : Strategy + Factory. Rôle de cette classe : CLIENT des stratégies. traiterDon demande
 * à RecompenseFactory la bonne stratégie, puis l'utilise sans savoir laquelle c'est.
 */
@Service
public class ServiceDon {

    @Autowired
    private FicheDonRepository ficheDonRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private AdministrateurRepository administrateurRepository;

    /** Étape 1 et 2 : enregistre la fiche (DEPOSE) et génère l'étiquette de suivi interne. */
    @Transactional
    public FicheDon deposer(Long idClient, DonFormulaire formulaire, List<String> nomsPhotos) {
        Client client = clientRepository.findById(idClient).orElseThrow();
        FicheDon fiche = new FicheDon(
                formulaire.getTitreJeu().trim(),
                Saisie.nettoyer(formulaire.getEditeur()),
                formulaire.getEtatDon(),
                Saisie.decimal(formulaire.getPrixAchat()),
                formulaire.isEstComplet(),
                formulaire.isEstComplet() ? null : Saisie.nettoyer(formulaire.getPiecesManquantes()),
                Saisie.nettoyer(formulaire.getDescription()),
                genererEtiquette());
        fiche.setNomsImages(nomsPhotos);
        client.deposerFicheDon(fiche);
        return ficheDonRepository.save(fiche);
    }

    /**
     * Étape 3 : le colis est reçu, l'inventaire commence (DEPOSE -> EN_CONTROLE).
     *
     * @return un message d'erreur, ou null si tout s'est bien passé
     */
    @Transactional
    public String receptionner(Long idDon, Long idAdmin) {
        Optional<FicheDon> trouvee = ficheDonRepository.findById(idDon);
        if (trouvee.isEmpty()) {
            return "Fiche de don introuvable.";
        }
        if (trouvee.get().getStatut() != StatutDon.DEPOSE) {
            return "Ce don a déjà été réceptionné.";
        }
        trouvee.get().changerStatut(StatutDon.EN_CONTROLE);
        trouvee.get().setControleur(administrateurRepository.findById(idAdmin).orElse(null));
        return null;
    }

    /**
     * Étape 4 (diagramme : traiterDon) : le don est validé et la contrepartie créditée.
     * La stratégie (complet : barème, incomplet : forfait) est choisie par la fabrique.
     *
     * @return le nombre de points crédités
     */
    @Transactional
    public int traiterDon(FicheDon fiche, Administrateur validateur, double prixValide) {
        StrategieRecompense strategie = RecompenseFactory.fabrique(fiche);
        int points = strategie.calculerPoints(fiche, prixValide);
        fiche.changerStatut(StatutDon.VALIDE);
        fiche.setPrixValide(prixValide > 0 ? prixValide : null);
        fiche.setContrepartie(points);
        fiche.setControleur(validateur);
        fiche.getClient().ajouterPoints(points);
        return points;
    }

    /** Étape 4 bis (diagramme : refuserDon) : aucune contrepartie. */
    @Transactional
    public void refuserDon(FicheDon fiche, Administrateur validateur) {
        fiche.changerStatut(StatutDon.REFUSE);
        fiche.setContrepartie(0);
        fiche.setControleur(validateur);
    }

    /**
     * Version utilisée par la page d'administration : l'administrateur indique, après inventaire,
     * si le jeu est complet et quel prix il retient.
     *
     * @return un message d'erreur, ou null si le don est validé
     */
    @Transactional
    public String valider(Long idDon, Long idAdmin, boolean complet, Double prixValide) {
        Optional<FicheDon> trouvee = ficheDonRepository.findById(idDon);
        if (trouvee.isEmpty()) {
            return "Fiche de don introuvable.";
        }
        FicheDon fiche = trouvee.get();
        if (fiche.getStatut() != StatutDon.EN_CONTROLE) {
            return "Le don doit d'abord être réceptionné (statut « en cours de contrôle »).";
        }
        if (complet && (prixValide == null || prixValide <= 0 || prixValide > 10000)) {
            return "Pour un jeu complet, saisissez un prix validé entre 0,01 et 10 000 €.";
        }
        fiche.setEstComplet(complet);
        Administrateur admin = administrateurRepository.findById(idAdmin).orElse(null);
        traiterDon(fiche, admin, prixValide == null ? 0 : prixValide);
        return null;
    }

    @Transactional
    public String refuser(Long idDon, Long idAdmin) {
        Optional<FicheDon> trouvee = ficheDonRepository.findById(idDon);
        if (trouvee.isEmpty()) {
            return "Fiche de don introuvable.";
        }
        if (trouvee.get().getStatut() != StatutDon.EN_CONTROLE) {
            return "Le don doit d'abord être réceptionné avant d'être refusé.";
        }
        refuserDon(trouvee.get(), administrateurRepository.findById(idAdmin).orElse(null));
        return null;
    }

    @Transactional(readOnly = true)
    public List<FicheDon> donsDuClient(Long idClient) {
        return ficheDonRepository.findByClientOrderByDateDepotDesc(clientRepository.findById(idClient).orElseThrow());
    }

    /** Une fiche, seulement si elle appartient à ce client. */
    @Transactional(readOnly = true)
    public Optional<FicheDon> donDuClient(Long idDon, Long idClient) {
        return ficheDonRepository.findById(idDon).filter(f -> f.getClient().getId().equals(idClient));
    }

    @Transactional(readOnly = true)
    public List<FicheDon> tousLesDons() {
        List<FicheDon> dons = ficheDonRepository.findAllByOrderByDateDepotDesc();
        dons.forEach(d -> d.getClient().getNomAffiche());
        return dons;
    }

    @Transactional(readOnly = true)
    public Optional<FicheDon> don(Long idDon) {
        Optional<FicheDon> fiche = ficheDonRepository.findById(idDon);
        fiche.ifPresent(f -> f.getClient().getNomAffiche());
        return fiche;
    }

    /** Étiquette interne : DON-AAAAMMJJ-XXXXXX (unique). */
    private String genererEtiquette() {
        String etiquette;
        do {
            etiquette = "DON-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                    + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
        } while (ficheDonRepository.existsByEtiquetteSuivi(etiquette));
        return etiquette;
    }
}
