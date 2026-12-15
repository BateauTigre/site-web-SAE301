package iut.nantes.sae301.boutique.service;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.boutique.entity.Client;
import iut.nantes.sae301.boutique.entity.Commande;
import iut.nantes.sae301.boutique.entity.LigneCommande;
import iut.nantes.sae301.boutique.entity.StatutCommande;
import iut.nantes.sae301.boutique.panier.LignePanier;
import iut.nantes.sae301.boutique.panier.Panier;
import iut.nantes.sae301.boutique.regles.ReglesFidelite;
import iut.nantes.sae301.boutique.repository.ClientRepository;
import iut.nantes.sae301.boutique.repository.CommandeRepository;
import iut.nantes.sae301.commun.LigneReservationDto;
import iut.nantes.sae301.commun.LigneReserveeDto;
import iut.nantes.sae301.commun.ReservationReponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Commandes : validation du panier avec réservation du stock sur le serveur 1, paiement simulé,
 * annulation (stock rendu), historique et expédition (administrateur).
 */
@Service
public class CommandeService {

    private static final Logger journal = LoggerFactory.getLogger(CommandeService.class);

    @Autowired
    private CommandeRepository commandeRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private CatalogueClient catalogueClient;

    /**
     * Valide le panier (besoin FE) :
     *  1. vérifie le palier de points choisi (avant toute réservation) ;
     *  2. demande au serveur 1 la réservation ATOMIQUE de toutes les lignes ;
     *  3. si le stock manque : met le panier à jour avec les quantités disponibles et explique pourquoi
     *     (le panier est conservé, le client peut réduire et recommencer) ;
     *  4. sinon : crée la commande EN_COURS avec les prix et titres renvoyés par le serveur 1.
     *
     * @param palier 0 (aucune réduction), 2000 ou 5000 points
     */
    @Transactional
    public ResultatCommande validerPanier(Long idClient, Panier panier, int palier, String adresse) {
        if (panier.estVide()) {
            return ResultatCommande.echec("Votre panier est vide.");
        }
        Client client = clientRepository.findById(idClient).orElseThrow();
        if (adresse == null || adresse.isBlank() || adresse.length() > 255) {
            return ResultatCommande.echec("Indiquez une adresse de livraison (255 caractères maximum).");
        }
        if (palier != 0) {
            if (palier != ReglesFidelite.PALIER_1_POINTS && palier != ReglesFidelite.PALIER_2_POINTS) {
                return ResultatCommande.echec("Palier de points inconnu.");
            }
            if (client.getPointsFidelite() < palier) {
                return ResultatCommande.echec("Vous n'avez pas assez de points pour ce palier.");
            }
            if (ReglesFidelite.reductionPourPalier(palier) >= panier.calculerTotal()) {
                return ResultatCommande.echec("La réduction ne peut pas dépasser le montant du panier.");
            }
        }

        // 2. Réservation sur le serveur 1 : UN seul appel pour tout le panier.
        List<LigneReservationDto> lignes = new ArrayList<>();
        for (LignePanier ligne : panier.getLignes()) {
            lignes.add(new LigneReservationDto(ligne.getIdJeu(), ligne.getQuantite()));
        }
        ReservationReponse reponse = catalogueClient.reserver(lignes);

        // 3. Stock insuffisant : on ajuste le panier et on explique.
        if (!reponse.reussie()) {
            return ResultatCommande.stockInsuffisant(ajusterPanier(panier, reponse.stocksDisponibles()));
        }

        // 4. Création de la commande avec les prix et titres officiels du serveur 1.
        try {
            for (LigneReserveeDto reservee : reponse.lignes()) {
                panier.mettreAJourPrix(reservee.idJeu(), reservee.prixUnitaire());
            }
            Commande commande = client.validerPanier(panier, genererNumero());
            commande.setAdresseLivraison(adresse.trim());
            if (palier != 0) {
                commande.appliquerReductionPoints(palier);
            }
            return ResultatCommande.reussite(commandeRepository.save(commande));
        } catch (RuntimeException e) {
            // La commande n'a pas pu être enregistrée : on rend le stock pour ne pas le bloquer.
            journal.error("Échec d'enregistrement de la commande, libération du stock réservé", e);
            catalogueClient.liberer(lignes);
            throw e;
        }
    }

    /**
     * Paiement simulé : EN_COURS -> PAYEE, retrait des points utilisés, crédit des points gagnés.
     *
     * @return un message d'erreur, ou null si le paiement est accepté
     */
    @Transactional
    public String payer(String numero, Long idClient) {
        Optional<Commande> trouvee = commandeDuClient(numero, idClient);
        if (trouvee.isEmpty()) {
            return "Commande introuvable.";
        }
        Commande commande = trouvee.get();
        if (commande.getStatut() != StatutCommande.EN_COURS) {
            return "Cette commande a déjà été traitée.";
        }
        Client client = commande.getClient();
        if (commande.getPointsUtilises() > client.getPointsFidelite()) {
            return "Votre solde de points ne suffit plus pour la réduction choisie. Annulez puis recommencez la commande.";
        }
        client.utiliserPoints(commande.getPointsUtilises());
        commande.changerStatut(StatutCommande.PAYEE);
        int gagnes = commande.calculerPointsGagnes();
        commande.setPointsGagnes(gagnes);
        client.ajouterPoints(gagnes);
        return null;
    }

    /**
     * Annulation d'une commande EN_COURS : le stock est d'abord rendu au serveur 1 ;
     * si le serveur 1 ne répond pas, l'exception remonte et la commande reste EN_COURS.
     */
    @Transactional
    public String annuler(String numero, Long idClient) {
        Optional<Commande> trouvee = commandeDuClient(numero, idClient);
        if (trouvee.isEmpty()) {
            return "Commande introuvable.";
        }
        return annulerCommande(trouvee.get());
    }

    /** Annulation par l'administrateur (commande abandonnée sans paiement). */
    @Transactional
    public String annulerParAdmin(String numero) {
        Optional<Commande> commande = commandeRepository.findByNumero(numero);
        if (commande.isEmpty()) {
            return "Commande introuvable.";
        }
        return annulerCommande(commande.get());
    }

    @Transactional
    public String expedier(String numero) {
        Optional<Commande> commande = commandeRepository.findByNumero(numero);
        if (commande.isEmpty()) {
            return "Commande introuvable.";
        }
        try {
            commande.get().changerStatut(StatutCommande.EXPEDIEE);
            return null;
        } catch (IllegalStateException e) {
            return e.getMessage();
        }
    }

    @Transactional(readOnly = true)
    public List<Commande> historique(Long idClient) {
        Client client = clientRepository.findById(idClient).orElseThrow();
        List<Commande> commandes = commandeRepository.findByClientOrderByDateCommandeDesc(client);
        commandes.forEach(c -> c.getLignes().size()); // charge les lignes pour la page
        return commandes;
    }

    /** Une commande, seulement si elle appartient à ce client (sinon vide : jamais celle d'un autre). */
    @Transactional(readOnly = true)
    public Optional<Commande> commandeDuClient(String numero, Long idClient) {
        if (numero == null) {
            return Optional.empty();
        }
        Optional<Commande> commande = commandeRepository.findByNumero(numero);
        if (commande.isEmpty() || !commande.get().getClient().getId().equals(idClient)) {
            return Optional.empty();
        }
        commande.get().getLignes().size();
        return commande;
    }

    @Transactional(readOnly = true)
    public List<Commande> toutesLesCommandes() {
        List<Commande> commandes = commandeRepository.findAllByOrderByDateCommandeDesc();
        commandes.forEach(c -> c.getClient().getNomAffiche());
        return commandes;
    }

    // ------------------------------------------------------------------

    private String annulerCommande(Commande commande) {
        if (commande.getStatut() != StatutCommande.EN_COURS) {
            return "Seule une commande en attente de paiement peut être annulée.";
        }
        List<LigneReservationDto> lignes = new ArrayList<>();
        for (LigneCommande ligne : commande.getLignes()) {
            lignes.add(new LigneReservationDto(ligne.getIdJeu(), ligne.getQuantite()));
        }
        catalogueClient.liberer(lignes);
        commande.changerStatut(StatutCommande.ANNULEE);
        return null;
    }

    /**
     * Ajuste le panier après un refus de réservation et construit le message pour le client.
     */
    private String ajusterPanier(Panier panier, Map<Long, Integer> disponibles) {
        StringBuilder message = new StringBuilder("Stock insuffisant : votre panier a été mis à jour. ");
        if (disponibles != null) {
            for (Map.Entry<Long, Integer> entree : disponibles.entrySet()) {
                String titre = titreDans(panier, entree.getKey());
                int dispo = Math.max(0, entree.getValue());
                if (dispo == 0) {
                    panier.retirerLigne(entree.getKey());
                    message.append("« ").append(titre).append(" » n'est plus disponible et a été retiré. ");
                } else {
                    panier.modifierQuantite(entree.getKey(), Math.min(dispo, Panier.QUANTITE_MAX_PAR_JEU));
                    message.append("« ").append(titre).append(" » : il ne reste que ").append(dispo)
                            .append(" exemplaire(s), la quantité a été ajustée. ");
                }
            }
        }
        message.append("Vérifiez votre panier puis validez à nouveau.");
        return message.toString();
    }

    private String titreDans(Panier panier, Long idJeu) {
        for (LignePanier ligne : panier.getLignes()) {
            if (ligne.getIdJeu().equals(idJeu)) {
                return ligne.getTitre();
            }
        }
        return "Jeu n°" + idJeu;
    }

    /** Numéro lisible et unique : CMD-AAAAMMJJ-XXXXXX. */
    private String genererNumero() {
        String numero;
        do {
            numero = "CMD-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-"
                    + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
        } while (commandeRepository.findByNumero(numero).isPresent());
        return numero;
    }
}
