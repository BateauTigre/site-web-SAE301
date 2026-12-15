package iut.nantes.sae301.boutique.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Fiche de don d'un jeu (diagramme : FicheDon). Circuit en 4 étapes validé par l'entrevue :
 *  1. le client remplit la fiche (DEPOSE) ; 2. une étiquette de suivi est générée et le jeu est envoyé ;
 *  3. l'administrateur le reçoit et fait l'inventaire (EN_CONTROLE) ;
 *  4. conclusion : VALIDE (points crédités) ou REFUSE (aucune contrepartie).
 *
 * Photos : le diagramme prévoit un seul attribut nomImage. Pour accepter plusieurs photos
 * (MAX_PHOTOS), il contient les noms de fichiers séparés par ";" (voir getNomsImages()).
 */
@Entity
public class FicheDon {

    public static final int MAX_PHOTOS = 3;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idDon;

    @Column(nullable = false, length = 150)
    private String titreJeu;

    @Column(length = 120)
    private String editeur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EtatDon etatJeuDon;

    /** Prix d'achat déclaré par le client (indicatif). */
    private Double prixAchat;

    @Column(nullable = false)
    private boolean estComplet;

    @Column(length = 500)
    private String piecesManquantes;

    /** Description libre du client. */
    @Column(length = 1000)
    private String informationsComplementaires;

    /** Noms des photos (UUID.ext) séparés par ";". */
    @Column(length = 400)
    private String nomImage;

    @Column(nullable = false)
    private LocalDateTime dateDepot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutDon statut;

    /** Points crédités au client (0 si refusé ou pas encore traité). */
    private Integer contrepartie = 0;

    /** Prix retenu par l'administrateur après contrôle. */
    private Double prixValide;

    /** Étiquette de suivi interne à coller sur le colis. */
    @Column(nullable = false, unique = true, length = 30)
    private String etiquetteSuivi;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_client")
    private Client client;

    /** Administrateur qui a contrôlé le don (0..1). */
    @ManyToOne
    @JoinColumn(name = "id_controleur")
    private Administrateur controleur;

    protected FicheDon() {
    }

    public FicheDon(String titreJeu, String editeur, EtatDon etatJeuDon, Double prixAchat, boolean estComplet,
                    String piecesManquantes, String informationsComplementaires, String etiquetteSuivi) {
        this.titreJeu = titreJeu;
        this.editeur = editeur;
        this.etatJeuDon = etatJeuDon;
        this.prixAchat = prixAchat;
        this.estComplet = estComplet;
        this.piecesManquantes = piecesManquantes;
        this.informationsComplementaires = informationsComplementaires;
        this.etiquetteSuivi = etiquetteSuivi;
        this.dateDepot = LocalDateTime.now();
        this.statut = StatutDon.DEPOSE;
    }

    /** Change le statut en respectant le circuit du dossier. */
    public void changerStatut(StatutDon nouveau) {
        boolean autorise = switch (statut) {
            case DEPOSE -> nouveau == StatutDon.EN_CONTROLE;
            case EN_CONTROLE -> nouveau == StatutDon.VALIDE || nouveau == StatutDon.REFUSE;
            case VALIDE, REFUSE -> false;
        };
        if (!autorise) {
            throw new IllegalStateException("Le don ne peut pas passer de « " + statut.getLibelle()
                    + " » à « " + nouveau.getLibelle() + " ».");
        }
        statut = nouveau;
    }

    public void setContrepartie(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("La contrepartie ne peut pas être négative.");
        }
        this.contrepartie = points;
    }

    /** Liste des noms de photos (vide s'il n'y en a pas). */
    public List<String> getNomsImages() {
        List<String> noms = new ArrayList<>();
        if (nomImage != null && !nomImage.isBlank()) {
            for (String nom : nomImage.split(";")) {
                noms.add(nom);
            }
        }
        return noms;
    }

    public void setNomsImages(List<String> noms) {
        this.nomImage = noms.isEmpty() ? null : String.join(";", noms);
    }

    // ------------------------------------------------------------------ accesseurs

    public Long getIdDon() {
        return idDon;
    }

    public String getTitreJeu() {
        return titreJeu;
    }

    public String getEditeur() {
        return editeur;
    }

    public EtatDon getEtatJeuDon() {
        return etatJeuDon;
    }

    public Double getPrixAchat() {
        return prixAchat;
    }

    public boolean isEstComplet() {
        return estComplet;
    }

    /** L'administrateur corrige après l'inventaire des composants. */
    public void setEstComplet(boolean estComplet) {
        this.estComplet = estComplet;
    }

    public String getPiecesManquantes() {
        return piecesManquantes;
    }

    public String getInformationsComplementaires() {
        return informationsComplementaires;
    }

    public String getNomImage() {
        return nomImage;
    }

    public LocalDateTime getDateDepot() {
        return dateDepot;
    }

    public StatutDon getStatut() {
        return statut;
    }

    public Integer getContrepartie() {
        return contrepartie;
    }

    public Double getPrixValide() {
        return prixValide;
    }

    public void setPrixValide(Double prixValide) {
        this.prixValide = prixValide;
    }

    public String getEtiquetteSuivi() {
        return etiquetteSuivi;
    }

    public Client getClient() {
        return client;
    }

    void setClient(Client client) {
        this.client = client;
    }

    public Administrateur getControleur() {
        return controleur;
    }

    public void setControleur(Administrateur controleur) {
        this.controleur = controleur;
    }

    public String getDateDepotTexte() {
        return FormatDate.jourHeure(dateDepot);
    }
}
