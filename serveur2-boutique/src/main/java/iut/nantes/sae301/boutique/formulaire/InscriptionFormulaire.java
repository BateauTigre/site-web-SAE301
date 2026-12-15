package iut.nantes.sae301.boutique.formulaire;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Champs du formulaire d'inscription. valider() renvoie les erreurs champ par champ
 * (clé = nom du champ) pour les afficher à côté du bon champ ; les valeurs saisies sont
 * renvoyées à la page (sauf les mots de passe).
 */
public class InscriptionFormulaire {

    /** Format simple d'adresse e-mail : texte@texte.domaine (sans espace). */
    public static final String MOTIF_EMAIL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";
    public static final int MOT_DE_PASSE_MIN = 8;
    /** BCrypt ne prend en compte que les 72 premiers octets. */
    public static final int MOT_DE_PASSE_MAX = 72;

    private String email;
    private String motDePasse;
    private String confirmation;
    private String nom;
    private String prenom;
    private String telephone;
    private String adresse;
    private String consentement;

    public Map<String, String> valider() {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (Saisie.estVide(email) || Saisie.tropLong(email, 150) || !email.trim().matches(MOTIF_EMAIL)) {
            erreurs.put("email", "Saisissez une adresse e-mail valide, par exemple nom@exemple.fr.");
        }
        if (motDePasse == null || motDePasse.length() < MOT_DE_PASSE_MIN) {
            erreurs.put("motDePasse", "Le mot de passe doit contenir au moins " + MOT_DE_PASSE_MIN + " caractères.");
        } else if (motDePasse.length() > MOT_DE_PASSE_MAX) {
            erreurs.put("motDePasse", "Le mot de passe ne doit pas dépasser " + MOT_DE_PASSE_MAX + " caractères.");
        } else if (!motDePasse.matches(".*[A-Za-z].*") || !motDePasse.matches(".*[0-9].*")) {
            erreurs.put("motDePasse", "Le mot de passe doit contenir au moins une lettre et un chiffre.");
        }
        if (motDePasse != null && !motDePasse.equals(confirmation)) {
            erreurs.put("confirmation", "Les deux mots de passe ne sont pas identiques.");
        }
        if (Saisie.estVide(nom) || Saisie.tropLong(nom, 80)) {
            erreurs.put("nom", "Le nom est obligatoire (80 caractères maximum).");
        }
        if (Saisie.estVide(prenom) || Saisie.tropLong(prenom, 80)) {
            erreurs.put("prenom", "Le prénom est obligatoire (80 caractères maximum).");
        }
        if (!Saisie.estVide(telephone) && !telephone.trim().matches("[0-9 +.]{6,20}")) {
            erreurs.put("telephone", "Le téléphone ne doit contenir que des chiffres, espaces, points ou +.");
        }
        if (Saisie.estVide(adresse) || Saisie.tropLong(adresse, 255)) {
            erreurs.put("adresse", "L'adresse de livraison est obligatoire (255 caractères maximum).");
        }
        if (consentement == null) {
            erreurs.put("consentement", "Vous devez accepter la politique de confidentialité pour créer un compte.");
        }
        return erreurs;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getConfirmation() {
        return confirmation;
    }

    public void setConfirmation(String confirmation) {
        this.confirmation = confirmation;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getConsentement() {
        return consentement;
    }

    public void setConsentement(String consentement) {
        this.consentement = consentement;
    }
}
