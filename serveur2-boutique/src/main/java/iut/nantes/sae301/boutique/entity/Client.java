package iut.nantes.sae301.boutique.entity;

import iut.nantes.sae301.boutique.panier.LignePanier;
import iut.nantes.sae301.boutique.panier.Panier;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Client authentifié (diagramme : Client). Il peut commander, déposer des dons et laisser des avis,
 * et il cumule des points de fidélité.
 */
@Entity
@DiscriminatorValue("CLIENT")
public class Client extends Utilisateur {

    @Column(length = 80)
    private String nom;

    @Column(length = 80)
    private String prenom;

    @Column(length = 20)
    private String telephone;

    @Column(length = 255)
    private String adresseLivraison;

    private Integer pointsFidelite = 0;

    /** Vrai quand le client a exercé son droit à l'oubli (compte anonymisé). */
    private boolean anonymise;

    /** Commandes du client (1 client -> 0..* commandes), comme le OneToMany du cours. */
    @OneToMany(mappedBy = "client")
    @OrderBy("dateCommande DESC")
    private List<Commande> commandes = new ArrayList<>();

    /** Fiches de don déposées par le client (0..*). */
    @OneToMany(mappedBy = "client")
    @OrderBy("dateDepot DESC")
    private List<FicheDon> fichesDon = new ArrayList<>();

    protected Client() {
    }

    public Client(String login, String passwordHache, boolean consentementRgpd, String nom, String prenom,
                  String telephone, String adresseLivraison) {
        super(login, passwordHache, consentementRgpd);
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.adresseLivraison = adresseLivraison;
        this.pointsFidelite = 0;
    }

    @Override
    public String getRole() {
        return "CLIENT";
    }

    /**
     * Transforme le panier en commande EN_COURS (diagramme : validerPanier():Commande).
     * Les prix et titres des lignes sont copiés (figés) dans la commande.
     * Le stock doit avoir été réservé AVANT (CommandeService s'en charge auprès du serveur 1).
     */
    public Commande validerPanier(Panier panier, String numero) {
        if (panier == null || panier.estVide()) {
            throw new IllegalStateException("Le panier est vide.");
        }
        Commande commande = new Commande(numero, this, adresseLivraison);
        for (LignePanier ligne : panier.getLignes()) {
            commande.ajouterLigne(new LigneCommande(ligne.getIdJeu(), ligne.getTitre(), ligne.getPrixUnitaire(),
                    ligne.getQuantite()));
        }
        commande.calculerMontantTotal();
        commandes.add(0, commande);
        return commande;
    }

    /** Historique des commandes, de la plus récente à la plus ancienne. */
    public List<Commande> consulterHistorique() {
        return commandes;
    }

    /** Rattache une nouvelle fiche de don à ce client. */
    public void deposerFicheDon(FicheDon fiche) {
        fiche.setClient(this);
        fichesDon.add(0, fiche);
    }

    public void ajouterPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("On ne peut pas ajouter un nombre de points négatif.");
        }
        pointsFidelite = pointsFidelite + points;
    }

    /** Retire des points ; refuse si le solde deviendrait négatif (diagramme). */
    public void utiliserPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Nombre de points invalide.");
        }
        if (points > pointsFidelite) {
            throw new IllegalStateException("Solde de points insuffisant.");
        }
        pointsFidelite = pointsFidelite - points;
    }

    /**
     * Droit à l'oubli (RGPD) : efface les données personnelles SANS supprimer la ligne,
     * pour garder l'intégrité des commandes archivées (dossier, diagramme : anonymiser()).
     * Le login est remplacé par une valeur unique et le mot de passe par une empreinte inutilisable :
     * plus personne ne peut se connecter à ce compte.
     */
    public void anonymiser(String empreinteInutilisable) {
        nom = "Client anonymisé";
        prenom = null;
        telephone = null;
        adresseLivraison = null;
        pointsFidelite = 0;
        anonymise = true;
        setLogin("anonyme-" + UUID.randomUUID() + "@supprime.invalid");
        setPassword(empreinteInutilisable);
        setConsentementRgpd(false);
        for (Commande commande : commandes) {
            commande.effacerAdresse();
        }
    }

    // ------------------------------------------------------------------ accesseurs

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

    public String getAdresseLivraison() {
        return adresseLivraison;
    }

    public void setAdresseLivraison(String adresseLivraison) {
        this.adresseLivraison = adresseLivraison;
    }

    public int getPointsFidelite() {
        return pointsFidelite;
    }

    public boolean isAnonymise() {
        return anonymise;
    }

    public List<Commande> getCommandes() {
        return commandes;
    }

    public List<FicheDon> getFichesDon() {
        return fichesDon;
    }

    /** Nom affiché dans l'en-tête du site. */
    public String getNomAffiche() {
        return prenom == null || prenom.isBlank() ? nom : prenom + " " + nom;
    }
}
