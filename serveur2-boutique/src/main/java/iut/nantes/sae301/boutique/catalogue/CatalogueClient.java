package iut.nantes.sae301.boutique.catalogue;

import iut.nantes.sae301.boutique.formulaire.RechercheFormulaire;
import iut.nantes.sae301.commun.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Client HTTP du serveur 2 vers l'API REST du serveur 1 (catalogue et stocks).
 * C'est le SEUL endroit du serveur 2 qui parle au serveur 1 : facile à tester et à remplacer.
 *
 * HORS COURS : RestClient (Spring). Il envoie une requête HTTP, convertit la réponse JSON en objet
 * Java (record du module commun) et lève une exception en cas d'erreur. Deux délais évitent que le
 * site reste bloqué si le serveur 1 ne répond pas : 2 s pour se connecter, 5 s pour la réponse.
 *
 * Performance : chaque page fait au plus un appel ici (jamais d'appel dans une boucle).
 */
@Component
public class CatalogueClient {

    private final RestClient restClient;

    /**
     * Injection par le constructeur (vue dans le cours, partie IoC) : Spring fournit les valeurs
     * lues dans application.properties.
     */
    public CatalogueClient(@Value("${boutique.catalogue.url}") String url,
                           @Value("${boutique.catalogue.cle}") String cle,
                           @Value("${boutique.catalogue.delai-connexion-ms:2000}") long delaiConnexion,
                           @Value("${boutique.catalogue.delai-lecture-ms:5000}") long delaiLecture) {
        SimpleClientHttpRequestFactory fabrique = new SimpleClientHttpRequestFactory();
        fabrique.setConnectTimeout(Duration.ofMillis(delaiConnexion));
        fabrique.setReadTimeout(Duration.ofMillis(delaiLecture));
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .defaultHeader(ApiCatalogue.ENTETE_CLE, cle)
                .requestFactory(fabrique)
                .build();
    }

    // ------------------------------------------------------------------ catalogue

    /** Recherche multicritère : un seul appel renvoie les jeux ET les listes des filtres. */
    public CatalogueReponse rechercher(RechercheFormulaire recherche) {
        return appeler(() -> restClient.get()
                .uri(uriBuilder -> construireUriRecherche(uriBuilder, recherche))
                .retrieve()
                .body(CatalogueReponse.class));
    }

    /** Fiche d'un jeu ; vide si le jeu n'existe pas (ou plus). */
    public Optional<JeuDto> jeu(Long idJeu) {
        try {
            return Optional.ofNullable(appeler(() -> restClient.get().uri("/api/jeux/{id}", idJeu)
                    .retrieve().body(JeuDto.class)));
        } catch (CatalogueRequeteException e) {
            if (e.getStatut() == 404) {
                return Optional.empty();
            }
            throw e;
        }
    }

    public ReferentielDto referentiel() {
        return appeler(() -> restClient.get().uri("/api/referentiel").retrieve().body(ReferentielDto.class));
    }

    // ------------------------------------------------------------------ administration

    public JeuDto creerJeu(JeuFormulaireDto formulaire) {
        return appeler(() -> restClient.post().uri("/api/jeux").body(formulaire).retrieve().body(JeuDto.class));
    }

    public JeuDto modifierJeu(Long idJeu, JeuFormulaireDto formulaire) {
        return appeler(() -> restClient.put().uri("/api/jeux/{id}", idJeu).body(formulaire)
                .retrieve().body(JeuDto.class));
    }

    public void supprimerJeu(Long idJeu) {
        appeler(() -> restClient.delete().uri("/api/jeux/{id}", idJeu).retrieve().toBodilessEntity());
    }

    public JeuDto reapprovisionner(Long idJeu, int quantite) {
        return appeler(() -> restClient.post().uri("/api/jeux/{id}/reapprovisionnement", idJeu)
                .body(new QuantiteDto(quantite)).retrieve().body(JeuDto.class));
    }

    public JeuDto modifierPrix(Long idJeu, double prix) {
        return appeler(() -> restClient.post().uri("/api/jeux/{id}/prix", idJeu)
                .body(new PrixDto(prix)).retrieve().body(JeuDto.class));
    }

    public AlertesDto alertes() {
        return appeler(() -> restClient.get().uri("/api/alertes").retrieve().body(AlertesDto.class));
    }

    public AlertesDto modifierSeuilAlerte(int seuil) {
        return appeler(() -> restClient.post().uri("/api/alertes/seuil").body(new SeuilDto(seuil))
                .retrieve().body(AlertesDto.class));
    }

    public void marquerAlerteLue(Long idNotification) {
        appeler(() -> restClient.post().uri("/api/alertes/{id}/lue", idNotification).retrieve().toBodilessEntity());
    }

    // ------------------------------------------------------------------ stock

    /**
     * Demande la réservation atomique des lignes. Renvoie toujours une réponse :
     * reussie = false (avec les stocks disponibles) si le serveur 1 répond 409.
     */
    public ReservationReponse reserver(List<LigneReservationDto> lignes) {
        try {
            return restClient.post().uri("/api/stock/reservations")
                    .body(new ReservationDemande(lignes))
                    .retrieve()
                    .body(ReservationReponse.class);
        } catch (HttpClientErrorException.Conflict e) {
            ReservationReponse reponse = e.getResponseBodyAs(ReservationReponse.class);
            if (reponse == null) {
                throw new CatalogueRequeteException("Stock insuffisant.", 409);
            }
            return reponse;
        } catch (HttpClientErrorException e) {
            throw new CatalogueRequeteException(messageDe(e), e.getStatusCode().value());
        } catch (RestClientException e) {
            throw new CatalogueIndisponibleException(e);
        }
    }

    /** Rend au stock les exemplaires d'une commande annulée. */
    public void liberer(List<LigneReservationDto> lignes) {
        appeler(() -> restClient.post().uri("/api/stock/liberations")
                .body(new ReservationDemande(lignes)).retrieve().toBodilessEntity());
    }

    // ------------------------------------------------------------------ outils

    /**
     * Exécute un appel et traduit les erreurs techniques en deux exceptions simples :
     *  - 4xx (requête refusée) -> CatalogueRequeteException avec le message du serveur 1 ;
     *  - serveur arrêté, délai dépassé, 5xx -> CatalogueIndisponibleException.
     */
    private <T> T appeler(Supplier<T> appel) {
        try {
            return appel.get();
        } catch (HttpClientErrorException e) {
            throw new CatalogueRequeteException(messageDe(e), e.getStatusCode().value());
        } catch (RestClientException e) {
            throw new CatalogueIndisponibleException(e);
        }
    }

    private String messageDe(HttpClientErrorException e) {
        try {
            MessageErreurDto corps = e.getResponseBodyAs(MessageErreurDto.class);
            if (corps != null && corps.message() != null) {
                return corps.message();
            }
        } catch (RuntimeException ignoree) {
            // corps illisible : message générique ci-dessous
        }
        return "Requête refusée par le catalogue.";
    }

    /**
     * Ajoute à l'adresse /api/jeux seulement les critères remplis.
     * Chaque valeur passe par une variable {nom} : Spring l'encode correctement dans l'URL
     * (accents, espaces, caractères spéciaux), au lieu d'une simple concaténation de texte.
     */
    private URI construireUriRecherche(UriBuilder uriBuilder, RechercheFormulaire r) {
        uriBuilder.path("/api/jeux");
        Map<String, Object> valeurs = new HashMap<>();
        ajouter(uriBuilder, valeurs, "age", "age", r.getAge());
        ajouter(uriBuilder, valeurs, "joueursMin", "joueursMin", r.getJoueursMin());
        ajouter(uriBuilder, valeurs, "joueursMax", "joueursMax", r.getJoueursMax());
        ajouter(uriBuilder, valeurs, "theme", "theme", r.getTheme());
        ajouter(uriBuilder, valeurs, "format", "format", r.getFormat());
        ajouter(uriBuilder, valeurs, "prixMin", "prixMin", r.getPrixMin());
        ajouter(uriBuilder, valeurs, "prixMax", "prixMax", r.getPrixMax());
        ajouter(uriBuilder, valeurs, "tri", "tri", r.getTri());
        if (r.getEtat() != null) {
            int i = 0;
            for (String etat : r.getEtat()) {
                ajouter(uriBuilder, valeurs, "etat", "etat" + i, etat);
                i++;
            }
        }
        return uriBuilder.build(valeurs);
    }

    private void ajouter(UriBuilder uriBuilder, Map<String, Object> valeurs, String parametre, String variable,
                         String valeur) {
        if (valeur != null && !valeur.isBlank()) {
            uriBuilder.queryParam(parametre, "{" + variable + "}");
            valeurs.put(variable, valeur.trim());
        }
    }
}
