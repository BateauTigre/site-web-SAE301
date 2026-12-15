package iut.nantes.sae301.catalogue.entity;

import iut.nantes.sae301.catalogue.observateur.ObservateurStock;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Un jeu de société du catalogue, avec son stock (diagramme de conception : classe Jeu).
 *
 * PATTERN : Observer. Rôle de cette classe : SUJET observé.
 * Pourquoi ici : quand le stock change (réservation, réapprovisionnement), Jeu prévient
 * ses observateurs (méthode notifier()) sans savoir ce qu'ils font. AlerteStockCritique
 * en est un : il crée une alerte si le stock passe sous le seuil. On peut ajouter d'autres
 * observateurs (journal, statistiques...) sans modifier Jeu.
 *
 * Un même titre peut exister deux fois : une ligne NEUF et une ligne OCCASION,
 * chacune avec son propre stock (décision de l'entrevue : l'état est rattaché au stock).
 */
@Entity
public class Jeu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idJeu;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private Double prix;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EtatJeu etat;

    // "format" est un mot réservé dans certains SGBD : la colonne s'appelle format_jeu.
    @Enumerated(EnumType.STRING)
    @Column(name = "format_jeu", nullable = false, length = 20)
    private FormatJeu format;

    @Column(nullable = false)
    private Integer ageMinimum;

    @Column(nullable = false)
    private Integer nbJoueursMin;

    @Column(nullable = false)
    private Integer nbJoueursMax;

    /** Durée moyenne d'une partie en minutes (ajout : critère "temps de jeu moyen" de l'entrevue). */
    private Integer dureePartie;

    /** Nom du fichier image (ex. "unlock.svg") : l'image elle-même est un fichier servi par le serveur 2. */
    @Column(length = 120)
    private String nomImage;

    @Column(nullable = false)
    private Integer quantiteStock;

    private LocalDate dateParution;

    /** Société qui édite le jeu (1 société par jeu). */
    @ManyToOne
    @JoinColumn(name = "id_societe")
    private SocieteJeu societe;

    /** Thématiques du jeu (1..*), comme le ManyToMany du projet JPA du cours. */
    @ManyToMany
    @JoinTable(name = "jeu_categorie",
            joinColumns = @JoinColumn(name = "id_jeu"),
            inverseJoinColumns = @JoinColumn(name = "id_categorie"))
    private Set<Categorie> categories = new HashSet<>();

    /** Prix obtenus par le jeu (0..*). Partagés entre la version neuve et la version d'occasion. */
    @ManyToMany
    @JoinTable(name = "jeu_distinction",
            joinColumns = @JoinColumn(name = "id_jeu"),
            inverseJoinColumns = @JoinColumn(name = "id_distinction"))
    private Set<Distinction> distinctions = new HashSet<>();

    /** Pour une extension : le jeu de base (association réflexive 0..1). */
    @ManyToOne
    @JoinColumn(name = "id_jeu_de_base")
    private Jeu jeuDeBase;

    /** Pour un jeu de base : ses extensions (0..*). */
    @OneToMany(mappedBy = "jeuDeBase")
    private List<Jeu> extensions = new ArrayList<>();

    /**
     * Observateurs du stock. @Transient : cette liste n'est PAS enregistrée en base,
     * elle n'existe que le temps du traitement (le service l'alimente avant une réservation).
     */
    @Transient
    private List<ObservateurStock> observateurs = new ArrayList<>();

    public Jeu() {
    }

    public Jeu(String titre, String description, Double prix, EtatJeu etat, FormatJeu format,
               Integer ageMinimum, Integer nbJoueursMin, Integer nbJoueursMax, Integer dureePartie,
               String nomImage, Integer quantiteStock, LocalDate dateParution, SocieteJeu societe) {
        if (prix == null || prix <= 0) {
            throw new IllegalArgumentException("Le prix doit être strictement positif");
        }
        if (quantiteStock == null || quantiteStock < 0) {
            throw new IllegalArgumentException("Le stock ne peut pas être négatif");
        }
        this.titre = titre;
        this.description = description;
        this.prix = prix;
        this.etat = etat;
        this.format = format;
        this.ageMinimum = ageMinimum;
        this.nbJoueursMin = nbJoueursMin;
        this.nbJoueursMax = nbJoueursMax;
        this.dureePartie = dureePartie;
        this.nomImage = nomImage;
        this.quantiteStock = quantiteStock;
        this.dateParution = dateParution;
        this.societe = societe;
    }

    // ------------------------------------------------------------------
    // Méthodes métier du diagramme
    // ------------------------------------------------------------------

    /**
     * Réserve des exemplaires : vérifie le stock, le décrémente puis prévient les observateurs.
     *
     * @return true si la réservation a eu lieu, false si le stock est insuffisant (rien ne change)
     */
    public boolean reserver(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité à réserver doit être positive");
        }
        if (quantiteStock < quantite) {
            return false;
        }
        quantiteStock = quantiteStock - quantite;
        notifier();
        return true;
    }

    /** Ajoute des exemplaires au stock (réapprovisionnement ou annulation d'une commande). */
    public void reapprovisionner(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité ajoutée doit être positive");
        }
        quantiteStock = quantiteStock + quantite;
        notifier();
    }

    /** Change le prix de vente (les commandes passées gardent leur prix : il est figé dans LigneCommande). */
    public void modifierPrix(double nouveauPrix) {
        if (nouveauPrix <= 0) {
            throw new IllegalArgumentException("Le prix doit être strictement positif");
        }
        this.prix = nouveauPrix;
    }

    /** Vrai si plus aucun exemplaire n'est disponible. */
    public boolean estEnRupture() {
        return quantiteStock == 0;
    }

    // ------------------------------------------------------------------
    // Pattern Observer : gestion des observateurs
    // ------------------------------------------------------------------

    public void ajouterObservateur(ObservateurStock observateur) {
        if (!observateurs.contains(observateur)) {
            observateurs.add(observateur);
        }
    }

    public void retirerObservateur(ObservateurStock observateur) {
        observateurs.remove(observateur);
    }

    /** Prévient chaque observateur que le stock de ce jeu vient de changer. */
    public void notifier() {
        for (ObservateurStock observateur : observateurs) {
            observateur.mettreAJour(this);
        }
    }

    // ------------------------------------------------------------------
    // Gestion des listes (comme addProduct/removeProduct dans le cours)
    // ------------------------------------------------------------------

    public void ajouterCategorie(Categorie categorie) {
        categories.add(categorie);
    }

    public void ajouterDistinction(Distinction distinction) {
        distinctions.add(distinction);
    }

    public void definirJeuDeBase(Jeu base) {
        if (this.jeuDeBase != null) {
            this.jeuDeBase.extensions.remove(this);
        }
        this.jeuDeBase = base;
        if (base != null) {
            base.extensions.add(this);
        }
    }

    // ------------------------------------------------------------------
    // Accesseurs
    // ------------------------------------------------------------------

    public Long getIdJeu() {
        return idJeu;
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

    public Double getPrix() {
        return prix;
    }

    public EtatJeu getEtat() {
        return etat;
    }

    public void setEtat(EtatJeu etat) {
        this.etat = etat;
    }

    public FormatJeu getFormat() {
        return format;
    }

    public void setFormat(FormatJeu format) {
        this.format = format;
    }

    public Integer getAgeMinimum() {
        return ageMinimum;
    }

    public void setAgeMinimum(Integer ageMinimum) {
        this.ageMinimum = ageMinimum;
    }

    public Integer getNbJoueursMin() {
        return nbJoueursMin;
    }

    public void setNbJoueursMin(Integer nbJoueursMin) {
        this.nbJoueursMin = nbJoueursMin;
    }

    public Integer getNbJoueursMax() {
        return nbJoueursMax;
    }

    public void setNbJoueursMax(Integer nbJoueursMax) {
        this.nbJoueursMax = nbJoueursMax;
    }

    public Integer getDureePartie() {
        return dureePartie;
    }

    public void setDureePartie(Integer dureePartie) {
        this.dureePartie = dureePartie;
    }

    public String getNomImage() {
        return nomImage;
    }

    public void setNomImage(String nomImage) {
        this.nomImage = nomImage;
    }

    public Integer getQuantiteStock() {
        return quantiteStock;
    }

    /** Réservé à la modification complète par l'administrateur (sinon : reserver / reapprovisionner). */
    public void setQuantiteStock(Integer quantiteStock) {
        if (quantiteStock == null || quantiteStock < 0) {
            throw new IllegalArgumentException("Le stock ne peut pas être négatif");
        }
        this.quantiteStock = quantiteStock;
    }

    public LocalDate getDateParution() {
        return dateParution;
    }

    public void setDateParution(LocalDate dateParution) {
        this.dateParution = dateParution;
    }

    public SocieteJeu getSociete() {
        return societe;
    }

    public void setSociete(SocieteJeu societe) {
        this.societe = societe;
    }

    public Set<Categorie> getCategories() {
        return categories;
    }

    public Set<Distinction> getDistinctions() {
        return distinctions;
    }

    public Jeu getJeuDeBase() {
        return jeuDeBase;
    }

    public List<Jeu> getExtensions() {
        return extensions;
    }

    public List<ObservateurStock> getObservateurs() {
        return observateurs;
    }
}
