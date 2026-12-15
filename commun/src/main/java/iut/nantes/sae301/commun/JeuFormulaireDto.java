package iut.nantes.sae301.commun;

import java.time.LocalDate;
import java.util.List;

/**
 * Données envoyées par l'administration (serveur 2) au serveur 1 pour créer ou modifier un jeu.
 * idJeuDeBase est rempli seulement pour une extension.
 */
public record JeuFormulaireDto(
        String titre,
        String description,
        Double prix,
        String etat,
        String format,
        Integer ageMinimum,
        Integer nbJoueursMin,
        Integer nbJoueursMax,
        Integer dureePartie,
        String nomImage,
        Integer quantiteStock,
        LocalDate dateParution,
        Long idSociete,
        List<String> categories,
        Long idJeuDeBase) {
}
