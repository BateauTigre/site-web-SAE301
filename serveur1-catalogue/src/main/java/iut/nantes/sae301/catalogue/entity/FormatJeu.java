package iut.nantes.sae301.catalogue.entity;

/**
 * Format matériel d'un jeu (diagramme de conception : enum FormatJeu).
 * LETTRES n'apparaît pas dans les diagrammes mais il est cité dans le rapport de conception
 * (8 formats) : il est ajouté ici et signalé comme écart dans le README.
 */
public enum FormatJeu {
    PLATEAU("Plateau"),
    CARTES("Cartes"),
    DES("Dés"),
    TUILES("Tuiles"),
    FIGURINES("Figurines"),
    PIONS_JETONS("Pions et jetons"),
    BOIS("Bois"),
    LETTRES("Lettres");

    private final String libelle;

    FormatJeu(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
