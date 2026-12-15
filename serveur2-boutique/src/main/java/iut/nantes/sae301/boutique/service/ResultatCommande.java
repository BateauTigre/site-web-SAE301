package iut.nantes.sae301.boutique.service;

import iut.nantes.sae301.boutique.entity.Commande;

/**
 * Résultat de la validation d'un panier : soit une commande créée, soit un message expliquant
 * pourquoi elle n'a pas pu l'être (stock insuffisant, points insuffisants...).
 * panierModifie vaut vrai quand le stock manquait : le panier a été ajusté et doit être revu.
 */
public record ResultatCommande(Commande commande, String message, boolean panierModifie) {

    public static ResultatCommande reussite(Commande commande) {
        return new ResultatCommande(commande, null, false);
    }

    public static ResultatCommande echec(String message) {
        return new ResultatCommande(null, message, false);
    }

    public static ResultatCommande stockInsuffisant(String message) {
        return new ResultatCommande(null, message, true);
    }

    public boolean reussie() {
        return commande != null;
    }
}
