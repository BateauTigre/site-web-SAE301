package iut.nantes.sae301.boutique.entity;

/** État estimé d'un jeu donné (diagramme : EXCELLENT, BON, MAUVAIS). */
public enum EtatDon {
    EXCELLENT("Excellent"),
    BON("Bon"),
    MAUVAIS("Mauvais");

    private final String libelle;

    EtatDon(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
