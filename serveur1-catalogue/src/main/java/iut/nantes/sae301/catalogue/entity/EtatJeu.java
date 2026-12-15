package iut.nantes.sae301.catalogue.entity;

/**
 * État d'un exemplaire en stock (diagramme de conception : enum EtatJeu).
 * L'état est rattaché au STOCK : un même titre peut exister en NEUF et en OCCASION,
 * ce qui donne deux lignes Jeu, chacune avec sa propre quantité.
 */
public enum EtatJeu {
    NEUF("Neuf"),
    OCCASION("Occasion");

    private final String libelle;

    EtatJeu(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
