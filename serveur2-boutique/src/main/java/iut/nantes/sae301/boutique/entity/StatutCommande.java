package iut.nantes.sae301.boutique.entity;

/** Statut d'une commande (diagramme : EN_COURS, PAYEE, EXPEDIEE, ANNULEE). */
public enum StatutCommande {
    EN_COURS("En attente de paiement"),
    PAYEE("Payée"),
    EXPEDIEE("Expédiée"),
    ANNULEE("Annulée");

    private final String libelle;

    StatutCommande(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
