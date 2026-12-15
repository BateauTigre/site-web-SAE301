package iut.nantes.sae301.boutique.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Administrateur de la boutique (diagramme : Administrateur).
 *
 * Les actions du diagramme (reapprovisionner, modifierPrix, modifierSeuilAlerte, validerDon,
 * refuserDon) sont dans AdministrationService et ServiceDon : une entité ne peut pas appeler
 * le serveur 1, et le dossier demande justement que l'administrateur "utilise des services"
 * au lieu de tout contenir (éviter le God Object).
 */
@Entity
@DiscriminatorValue("ADMIN")
public class Administrateur extends Utilisateur {

    protected Administrateur() {
    }

    public Administrateur(String login, String passwordHache) {
        super(login, passwordHache, true);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
