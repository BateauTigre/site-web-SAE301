package iut.nantes.sae301.boutique.entity;

/** Étapes du circuit d'un don (diagramme : DEPOSE, EN_CONTROLE, VALIDE, REFUSE). */
public enum StatutDon {
    DEPOSE("Déposé, en attente de réception"),
    EN_CONTROLE("Reçu, en cours de contrôle"),
    VALIDE("Validé"),
    REFUSE("Refusé");

    private final String libelle;

    StatutDon(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
