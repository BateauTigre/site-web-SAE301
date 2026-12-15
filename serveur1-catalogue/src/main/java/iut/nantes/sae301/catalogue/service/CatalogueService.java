package iut.nantes.sae301.catalogue.service;

import iut.nantes.sae301.catalogue.entity.*;
import iut.nantes.sae301.catalogue.exception.JeuIntrouvableException;
import iut.nantes.sae301.catalogue.filtre.CritereFiltre;
import iut.nantes.sae301.catalogue.observateur.AlerteStockCritique;
import iut.nantes.sae301.catalogue.repository.CategorieRepository;
import iut.nantes.sae301.catalogue.repository.JeuRepository;
import iut.nantes.sae301.catalogue.repository.SocieteJeuRepository;
import iut.nantes.sae301.catalogue.tri.CritereTri;
import iut.nantes.sae301.catalogue.tri.TriParTitre;
import iut.nantes.sae301.commun.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Service du catalogue : recherche (filtres + tris), fiche d'un jeu, et gestion des jeux
 * par l'administrateur (ajout, modification, suppression, prix, réapprovisionnement).
 *
 * HORS COURS : @Transactional. Spring ouvre une transaction avant la méthode et la valide (COMMIT)
 * à la fin, ou l'annule (ROLLBACK) si une exception sort de la méthode. readOnly = true indique
 * une simple lecture.
 */
@Service
public class CatalogueService {

    @Autowired
    private JeuRepository jeuRepository;

    @Autowired
    private CategorieRepository categorieRepository;

    @Autowired
    private SocieteJeuRepository societeJeuRepository;

    @Autowired
    private AlerteStockCritique alerteStockCritique;

    /**
     * Recherche dans le catalogue : charge les jeux, applique le filtre Composite puis le tri Strategy.
     */
    @Transactional(readOnly = true)
    public CatalogueReponse rechercher(CritereFiltre filtre, CritereTri tri) {
        List<Jeu> tousLesJeux = jeuRepository.findAllAvecDetails();
        Catalogue catalogue = new Catalogue(tousLesJeux);
        List<JeuDto> jeux = new ArrayList<>();
        for (Jeu jeu : catalogue.filtrerEtTrier(filtre, tri)) {
            jeux.add(ConvertisseurJeu.versDto(jeu, false));
        }
        // Bornes des curseurs : calculées sur tout le catalogue (pas seulement sur les jeux trouvés),
        // pour que les curseurs gardent la même échelle quels que soient les filtres choisis.
        Double prixMinimum = null;
        Double prixMaximum = null;
        Integer joueursMinimum = null;
        Integer joueursMaximum = null;
        for (Jeu jeu : tousLesJeux) {
            if (prixMinimum == null || jeu.getPrix() < prixMinimum) {
                prixMinimum = jeu.getPrix();
            }
            if (prixMaximum == null || jeu.getPrix() > prixMaximum) {
                prixMaximum = jeu.getPrix();
            }
            if (joueursMinimum == null || jeu.getNbJoueursMin() < joueursMinimum) {
                joueursMinimum = jeu.getNbJoueursMin();
            }
            if (joueursMaximum == null || jeu.getNbJoueursMax() > joueursMaximum) {
                joueursMaximum = jeu.getNbJoueursMax();
            }
        }
        return new CatalogueReponse(jeux, libellesCategories(), nomsFormats(),
                prixMinimum, prixMaximum, joueursMinimum, joueursMaximum);
    }

    /** Fiche complète d'un jeu (avec ses extensions). */
    @Transactional(readOnly = true)
    public JeuDto getJeu(Long idJeu) {
        return ConvertisseurJeu.versDto(trouver(idJeu), true);
    }

    /** Listes nécessaires au formulaire d'administration d'un jeu. */
    @Transactional(readOnly = true)
    public ReferentielDto referentiel() {
        List<SocieteDto> societes = new ArrayList<>();
        for (SocieteJeu societe : societeJeuRepository.findAllByOrderByNomAsc()) {
            societes.add(new SocieteDto(societe.getIdSociete(), societe.getNom()));
        }
        List<JeuResumeDto> jeux = new ArrayList<>();
        Catalogue catalogue = new Catalogue(jeuRepository.findAll());
        for (Jeu jeu : catalogue.filtrerEtTrier(null, new TriParTitre())) {
            jeux.add(ConvertisseurJeu.versResume(jeu));
        }
        return new ReferentielDto(libellesCategories(), societes, nomsFormats(), jeux);
    }

    @Transactional
    public JeuDto creer(JeuFormulaireDto formulaire) {
        ValidationJeu.valider(formulaire);
        Jeu jeu = new Jeu(formulaire.titre().trim(), formulaire.description(), formulaire.prix(),
                EtatJeu.valueOf(formulaire.etat()), FormatJeu.valueOf(formulaire.format()),
                formulaire.ageMinimum(), formulaire.nbJoueursMin(), formulaire.nbJoueursMax(),
                formulaire.dureePartie(), formulaire.nomImage(), formulaire.quantiteStock(),
                formulaire.dateParution(), null);
        appliquerAssociations(jeu, formulaire);
        jeu = jeuRepository.save(jeu);
        return ConvertisseurJeu.versDto(jeu, true);
    }

    @Transactional
    public JeuDto modifier(Long idJeu, JeuFormulaireDto formulaire) {
        ValidationJeu.valider(formulaire);
        Jeu jeu = trouver(idJeu);
        if (formulaire.idJeuDeBase() != null && formulaire.idJeuDeBase().equals(idJeu)) {
            throw new IllegalArgumentException("Un jeu ne peut pas être sa propre extension.");
        }
        jeu.setTitre(formulaire.titre().trim());
        jeu.setDescription(formulaire.description());
        jeu.modifierPrix(formulaire.prix());
        jeu.setEtat(EtatJeu.valueOf(formulaire.etat()));
        jeu.setFormat(FormatJeu.valueOf(formulaire.format()));
        jeu.setAgeMinimum(formulaire.ageMinimum());
        jeu.setNbJoueursMin(formulaire.nbJoueursMin());
        jeu.setNbJoueursMax(formulaire.nbJoueursMax());
        jeu.setDureePartie(formulaire.dureePartie());
        jeu.setNomImage(formulaire.nomImage());
        jeu.setDateParution(formulaire.dateParution());
        jeu.setQuantiteStock(formulaire.quantiteStock());
        jeu.getCategories().clear();
        appliquerAssociations(jeu, formulaire);
        return ConvertisseurJeu.versDto(jeu, true);
    }

    /**
     * Supprime un jeu. Les commandes passées ne sont pas touchées : elles gardent
     * une copie du titre et du prix (pas de clé étrangère entre les deux bases).
     */
    @Transactional
    public void supprimer(Long idJeu) {
        Jeu jeu = trouver(idJeu);
        // Les extensions de ce jeu deviennent des jeux "sans jeu de base".
        for (Jeu extension : new ArrayList<>(jeu.getExtensions())) {
            extension.definirJeuDeBase(null);
        }
        jeu.definirJeuDeBase(null);
        jeu.getCategories().clear();
        jeu.getDistinctions().clear();
        jeuRepository.delete(jeu);
    }

    /** Réapprovisionnement par l'administrateur (le verrou évite un conflit avec une réservation). */
    @Transactional
    public JeuDto reapprovisionner(Long idJeu, Integer quantite) {
        if (quantite == null || quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être un entier positif.");
        }
        Jeu jeu = jeuRepository.findByIdPourMiseAJour(idJeu).orElseThrow(() -> new JeuIntrouvableException(idJeu));
        jeu.ajouterObservateur(alerteStockCritique);
        jeu.reapprovisionner(quantite);
        return ConvertisseurJeu.versDto(jeu, true);
    }

    @Transactional
    public JeuDto modifierPrix(Long idJeu, Double prix) {
        if (prix == null || prix <= 0) {
            throw new IllegalArgumentException("Le prix doit être strictement positif.");
        }
        Jeu jeu = trouver(idJeu);
        jeu.modifierPrix(prix);
        return ConvertisseurJeu.versDto(jeu, true);
    }

    // ------------------------------------------------------------------

    private void appliquerAssociations(Jeu jeu, JeuFormulaireDto formulaire) {
        if (formulaire.idSociete() != null) {
            jeu.setSociete(societeJeuRepository.findById(formulaire.idSociete())
                    .orElseThrow(() -> new IllegalArgumentException("Société inconnue.")));
        } else {
            jeu.setSociete(null);
        }
        for (String libelle : formulaire.categories()) {
            Categorie categorie = categorieRepository.findByLibelle(libelle)
                    .orElseThrow(() -> new IllegalArgumentException("Catégorie inconnue : " + libelle));
            jeu.ajouterCategorie(categorie);
        }
        if (formulaire.idJeuDeBase() != null) {
            Jeu base = trouver(formulaire.idJeuDeBase());
            jeu.definirJeuDeBase(base);
        } else {
            jeu.definirJeuDeBase(null);
        }
    }

    private Jeu trouver(Long idJeu) {
        return jeuRepository.findById(idJeu).orElseThrow(() -> new JeuIntrouvableException(idJeu));
    }

    private List<String> libellesCategories() {
        List<String> libelles = new ArrayList<>();
        for (Categorie categorie : categorieRepository.findAllByOrderByLibelleAsc()) {
            libelles.add(categorie.getLibelle());
        }
        return libelles;
    }

    private List<String> nomsFormats() {
        List<String> formats = new ArrayList<>();
        for (FormatJeu format : FormatJeu.values()) {
            formats.add(format.name());
        }
        return formats;
    }
}
