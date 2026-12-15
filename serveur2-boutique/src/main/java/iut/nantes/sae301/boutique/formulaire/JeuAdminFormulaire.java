package iut.nantes.sae301.boutique.formulaire;

import iut.nantes.sae301.commun.JeuDto;
import iut.nantes.sae301.commun.JeuFormulaireDto;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Formulaire d'ajout ou de modification d'un jeu (espace administrateur).
 * Il est vérifié ici champ par champ, puis transformé en JeuFormulaireDto pour le serveur 1.
 */
public class JeuAdminFormulaire {

    private String titre;
    private String description;
    private String prix;
    private String etat;
    private String format;
    private String ageMinimum;
    private String nbJoueursMin;
    private String nbJoueursMax;
    private String dureePartie;
    private String nomImage;
    private String quantiteStock;
    private String dateParution;
    private String idSociete;
    private List<String> categories = new ArrayList<>();
    private String idJeuDeBase;

    /** Prépare le formulaire de modification à partir d'un jeu existant. */
    public static JeuAdminFormulaire depuis(JeuDto jeu) {
        JeuAdminFormulaire f = new JeuAdminFormulaire();
        f.titre = jeu.titre();
        f.description = jeu.description();
        f.prix = String.valueOf(jeu.prix());
        f.etat = jeu.etat();
        f.format = jeu.format();
        f.ageMinimum = String.valueOf(jeu.ageMinimum());
        f.nbJoueursMin = String.valueOf(jeu.nbJoueursMin());
        f.nbJoueursMax = String.valueOf(jeu.nbJoueursMax());
        f.dureePartie = jeu.dureePartie() == null ? "" : String.valueOf(jeu.dureePartie());
        f.nomImage = jeu.nomImage();
        f.quantiteStock = String.valueOf(jeu.quantiteStock());
        f.dateParution = jeu.dateParution() == null ? "" : jeu.dateParution().toString();
        f.idSociete = jeu.idSociete() == null ? "" : String.valueOf(jeu.idSociete());
        f.categories = new ArrayList<>(jeu.categories());
        f.idJeuDeBase = jeu.jeuDeBase() == null ? "" : String.valueOf(jeu.jeuDeBase().idJeu());
        return f;
    }

    public Map<String, String> valider() {
        Map<String, String> erreurs = new LinkedHashMap<>();
        if (Saisie.estVide(titre) || Saisie.tropLong(titre, 150)) {
            erreurs.put("titre", "Le titre est obligatoire (150 caractères maximum).");
        }
        if (Saisie.tropLong(description, 2000)) {
            erreurs.put("description", "2000 caractères maximum.");
        }
        Double p = Saisie.decimal(prix);
        if (p == null || p <= 0 || p > 10000) {
            erreurs.put("prix", "Le prix doit être un nombre entre 0,01 et 10 000.");
        }
        if (!"NEUF".equals(etat) && !"OCCASION".equals(etat)) {
            erreurs.put("etat", "Choisissez Neuf ou Occasion.");
        }
        if (Saisie.estVide(format) || !format.matches("[A-Z_]{1,20}")) {
            erreurs.put("format", "Choisissez un format.");
        }
        Integer age = Saisie.entier(ageMinimum);
        if (age == null || age < 0 || age > 99) {
            erreurs.put("ageMinimum", "L'âge minimum doit être un entier entre 0 et 99.");
        }
        Integer jMin = Saisie.entier(nbJoueursMin);
        Integer jMax = Saisie.entier(nbJoueursMax);
        if (jMin == null || jMin < 1 || jMin > 99) {
            erreurs.put("nbJoueursMin", "Entier entre 1 et 99.");
        }
        if (jMax == null || jMax < 1 || jMax > 99) {
            erreurs.put("nbJoueursMax", "Entier entre 1 et 99.");
        } else if (jMin != null && jMin > jMax) {
            erreurs.put("nbJoueursMax", "Le maximum doit être supérieur ou égal au minimum.");
        }
        if (!Saisie.estVide(dureePartie)) {
            Integer duree = Saisie.entier(dureePartie);
            if (duree == null || duree <= 0 || duree > 1000) {
                erreurs.put("dureePartie", "Durée en minutes entre 1 et 1000.");
            }
        }
        if (!Saisie.estVide(nomImage) && !nomImage.trim().matches("[a-z0-9-]+\\.(svg|jpg|jpeg|png|webp)")) {
            erreurs.put("nomImage", "Nom de fichier en minuscules, chiffres et tirets, ex. azul.svg.");
        }
        Integer stock = Saisie.entier(quantiteStock);
        if (stock == null || stock < 0 || stock > 100000) {
            erreurs.put("quantiteStock", "Le stock doit être un entier positif ou nul.");
        }
        if (!Saisie.estVide(dateParution)) {
            try {
                LocalDate.parse(dateParution.trim());
            } catch (DateTimeParseException e) {
                erreurs.put("dateParution", "Date invalide.");
            }
        }
        if (!Saisie.estVide(idSociete) && Saisie.entierLong(idSociete) == null) {
            erreurs.put("idSociete", "Éditeur inconnu.");
        }
        if (categories.isEmpty()) {
            erreurs.put("categories", "Cochez au moins une thématique.");
        }
        if (!Saisie.estVide(idJeuDeBase) && Saisie.entierLong(idJeuDeBase) == null) {
            erreurs.put("idJeuDeBase", "Jeu de base inconnu.");
        }
        return erreurs;
    }

    /** À appeler seulement si valider() n'a trouvé aucune erreur. */
    public JeuFormulaireDto versDto() {
        return new JeuFormulaireDto(
                titre.trim(),
                Saisie.nettoyer(description),
                Saisie.decimal(prix),
                etat,
                format,
                Saisie.entier(ageMinimum),
                Saisie.entier(nbJoueursMin),
                Saisie.entier(nbJoueursMax),
                Saisie.entier(dureePartie),
                Saisie.nettoyer(nomImage),
                Saisie.entier(quantiteStock),
                Saisie.estVide(dateParution) ? null : LocalDate.parse(dateParution.trim()),
                Saisie.entierLong(idSociete),
                categories,
                Saisie.entierLong(idJeuDeBase));
    }

    public boolean categorieCochee(String libelle) {
        return categories.contains(libelle);
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPrix() {
        return prix;
    }

    public void setPrix(String prix) {
        this.prix = prix;
    }

    public String getEtat() {
        return etat;
    }

    public void setEtat(String etat) {
        this.etat = etat;
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    public String getAgeMinimum() {
        return ageMinimum;
    }

    public void setAgeMinimum(String ageMinimum) {
        this.ageMinimum = ageMinimum;
    }

    public String getNbJoueursMin() {
        return nbJoueursMin;
    }

    public void setNbJoueursMin(String nbJoueursMin) {
        this.nbJoueursMin = nbJoueursMin;
    }

    public String getNbJoueursMax() {
        return nbJoueursMax;
    }

    public void setNbJoueursMax(String nbJoueursMax) {
        this.nbJoueursMax = nbJoueursMax;
    }

    public String getDureePartie() {
        return dureePartie;
    }

    public void setDureePartie(String dureePartie) {
        this.dureePartie = dureePartie;
    }

    public String getNomImage() {
        return nomImage;
    }

    public void setNomImage(String nomImage) {
        this.nomImage = nomImage;
    }

    public String getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(String quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public String getDateParution() {
        return dateParution;
    }

    public void setDateParution(String dateParution) {
        this.dateParution = dateParution;
    }

    public String getIdSociete() {
        return idSociete;
    }

    public void setIdSociete(String idSociete) {
        this.idSociete = idSociete;
    }

    public List<String> getCategories() {
        return categories;
    }

    public void setCategories(List<String> categories) {
        this.categories = categories == null ? new ArrayList<>() : categories;
    }

    public String getIdJeuDeBase() {
        return idJeuDeBase;
    }

    public void setIdJeuDeBase(String idJeuDeBase) {
        this.idJeuDeBase = idJeuDeBase;
    }
}
