package iut.nantes.sae301.boutique.service;

import iut.nantes.sae301.boutique.catalogue.CatalogueClient;
import iut.nantes.sae301.boutique.catalogue.CatalogueIndisponibleException;
import iut.nantes.sae301.boutique.entity.*;
import iut.nantes.sae301.boutique.formulaire.RechercheFormulaire;
import iut.nantes.sae301.boutique.regles.ReglesFidelite;
import iut.nantes.sae301.boutique.repository.CommandeRepository;
import iut.nantes.sae301.boutique.repository.FicheDonRepository;
import iut.nantes.sae301.commun.AlertesDto;
import iut.nantes.sae301.commun.CatalogueReponse;
import iut.nantes.sae301.commun.JeuDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Calcule le tableau de bord analytique de l'administrateur pour une période donnée
 * (diagramme d'activités : période choisie, chiffre d'affaires, panier moyen, volumes par statut,
 * catégories phares, valeur du stock, ruptures et alertes, dons) et l'export CSV du rapport.
 *
 * Appels au serveur 1 : 2 (catalogue complet + alertes), quelle que soit la période.
 */
@Service
public class TableauDeBordService {

    private static final Set<StatutCommande> STATUTS_VENDUS = Set.of(StatutCommande.PAYEE, StatutCommande.EXPEDIEE);

    @Autowired
    private CommandeRepository commandeRepository;

    @Autowired
    private FicheDonRepository ficheDonRepository;

    @Autowired
    private CatalogueClient catalogueClient;

    @Transactional(readOnly = true)
    public TableauDeBord calculer(LocalDate debut, LocalDate fin) {
        List<Commande> commandes = commandeRepository.findByStatutInAndDateCommandeBetween(
                EnumSet.allOf(StatutCommande.class), debut.atStartOfDay(), fin.plusDays(1).atStartOfDay());

        // Ventes
        double chiffreAffaires = 0;
        long payees = 0;
        int articles = 0;
        Map<String, Long> parStatut = new LinkedHashMap<>();
        for (StatutCommande statut : StatutCommande.values()) {
            parStatut.put(statut.getLibelle(), 0L);
        }
        Map<Long, Long> quantitesParJeu = new HashMap<>();
        Map<Long, String> titres = new HashMap<>();
        for (Commande commande : commandes) {
            parStatut.merge(commande.getStatut().getLibelle(), 1L, Long::sum);
            if (STATUTS_VENDUS.contains(commande.getStatut())) {
                chiffreAffaires += commande.getMontantTotal();
                payees++;
                for (LigneCommande ligne : commande.getLignes()) {
                    articles += ligne.getQuantite();
                    quantitesParJeu.merge(ligne.getIdJeu(), (long) ligne.getQuantite(), Long::sum);
                    titres.putIfAbsent(ligne.getIdJeu(), ligne.getTitreJeu());
                }
            }
        }
        double panierMoyen = payees == 0 ? 0 : chiffreAffaires / payees;

        List<TableauDeBord.Ligne> topJeux = new ArrayList<>();
        quantitesParJeu.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(5)
                .forEach(e -> topJeux.add(new TableauDeBord.Ligne(titres.get(e.getKey()), e.getValue())));

        // Stock et catégories : données du serveur 1
        boolean catalogueDisponible = true;
        double valeurStock = 0;
        int ruptures = 0;
        int sousSeuil = 0;
        int seuil = 0;
        List<TableauDeBord.Ligne> categories = new ArrayList<>();
        try {
            CatalogueReponse catalogue = catalogueClient.rechercher(new RechercheFormulaire());
            AlertesDto alertes = catalogueClient.alertes();
            seuil = alertes.seuil();
            Map<String, Long> parCategorie = new HashMap<>();
            for (JeuDto jeu : catalogue.jeux()) {
                valeurStock += jeu.prix() * jeu.quantiteStock();
                if (jeu.quantiteStock() == 0) {
                    ruptures++;
                } else if (jeu.quantiteStock() < seuil) {
                    sousSeuil++;
                }
                Long vendus = quantitesParJeu.get(jeu.idJeu());
                if (vendus != null) {
                    for (String categorie : jeu.categories()) {
                        parCategorie.merge(categorie, vendus, Long::sum);
                    }
                }
            }
            parCategorie.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .limit(5)
                    .forEach(e -> categories.add(new TableauDeBord.Ligne(e.getKey(), e.getValue())));
        } catch (CatalogueIndisponibleException e) {
            catalogueDisponible = false;
        }

        // Dons de la période
        long recus = 0;
        long valides = 0;
        long refuses = 0;
        long pointsDons = 0;
        for (FicheDon don : ficheDonRepository.findAllByOrderByDateDepotDesc()) {
            LocalDate jour = don.getDateDepot().toLocalDate();
            if (jour.isBefore(debut) || jour.isAfter(fin)) {
                continue;
            }
            recus++;
            if (don.getStatut() == StatutDon.VALIDE) {
                valides++;
                pointsDons += don.getContrepartie();
            } else if (don.getStatut() == StatutDon.REFUSE) {
                refuses++;
            }
        }

        return new TableauDeBord(debut, fin, ReglesFidelite.arrondir(chiffreAffaires), payees,
                ReglesFidelite.arrondir(panierMoyen), articles, parStatut, topJeux, categories, catalogueDisponible,
                ReglesFidelite.arrondir(valeurStock), ruptures, sousSeuil, seuil, recus, valides, refuses, pointsDons);
    }

    /**
     * Rapport au format CSV (séparateur ";" pour l'ouvrir directement dans un tableur en français).
     */
    public String exporterCsv(TableauDeBord t) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        StringBuilder csv = new StringBuilder();
        csv.append("Indicateur;Valeur\n");
        csv.append("Période;").append(t.debut().format(format)).append(" - ").append(t.fin().format(format)).append('\n');
        csv.append("Chiffre d'affaires (€);").append(nombre(t.chiffreAffaires())).append('\n');
        csv.append("Commandes payées ou expédiées;").append(t.nombreCommandesPayees()).append('\n');
        csv.append("Panier moyen (€);").append(nombre(t.panierMoyen())).append('\n');
        csv.append("Articles vendus;").append(t.articlesVendus()).append('\n');
        for (Map.Entry<String, Long> e : t.commandesParStatut().entrySet()) {
            csv.append("Commandes « ").append(e.getKey()).append(" »;").append(e.getValue()).append('\n');
        }
        for (TableauDeBord.Ligne ligne : t.jeuxLesPlusVendus()) {
            csv.append("Jeu vendu : ").append(texte(ligne.libelle())).append(';').append(ligne.quantite()).append('\n');
        }
        for (TableauDeBord.Ligne ligne : t.categoriesPhares()) {
            csv.append("Catégorie : ").append(texte(ligne.libelle())).append(';').append(ligne.quantite()).append('\n');
        }
        if (t.catalogueDisponible()) {
            csv.append("Valeur du stock (€);").append(nombre(t.valeurStock())).append('\n');
            csv.append("Jeux en rupture;").append(t.nombreRuptures()).append('\n');
            csv.append("Jeux sous le seuil d'alerte (").append(t.seuilAlerte()).append(");").append(t.nombreSousSeuil()).append('\n');
        } else {
            csv.append("Stock;catalogue indisponible\n");
        }
        csv.append("Dons reçus;").append(t.donsRecus()).append('\n');
        csv.append("Dons validés;").append(t.donsValides()).append('\n');
        csv.append("Dons refusés;").append(t.donsRefuses()).append('\n');
        csv.append("Points distribués (dons);").append(t.pointsDistribuesDons()).append('\n');
        return csv.toString();
    }

    private String nombre(double valeur) {
        return String.format(Locale.FRANCE, "%.2f", valeur);
    }

    /** Neutralise ";" et les formules de tableur (=, +, -, @) dans un texte venu de la base. */
    private String texte(String valeur) {
        String propre = valeur == null ? "" : valeur.replace(';', ',').replace('\n', ' ');
        if (!propre.isEmpty() && "=+-@".indexOf(propre.charAt(0)) >= 0) {
            propre = "'" + propre;
        }
        return propre;
    }
}
