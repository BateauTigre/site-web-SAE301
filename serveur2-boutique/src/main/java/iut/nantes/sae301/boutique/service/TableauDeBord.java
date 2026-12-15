package iut.nantes.sae301.boutique.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Chiffres du tableau de bord analytique (amélioration majeure du dossier) pour une période.
 * catalogueDisponible = false si le serveur 1 n'a pas répondu (chiffres de stock absents).
 */
public record TableauDeBord(
        LocalDate debut,
        LocalDate fin,
        double chiffreAffaires,
        long nombreCommandesPayees,
        double panierMoyen,
        int articlesVendus,
        Map<String, Long> commandesParStatut,
        List<Ligne> jeuxLesPlusVendus,
        List<Ligne> categoriesPhares,
        boolean catalogueDisponible,
        double valeurStock,
        int nombreRuptures,
        int nombreSousSeuil,
        int seuilAlerte,
        long donsRecus,
        long donsValides,
        long donsRefuses,
        long pointsDistribuesDons) {

    /** Une ligne de classement : libellé et quantité. */
    public record Ligne(String libelle, long quantite) {
    }
}
