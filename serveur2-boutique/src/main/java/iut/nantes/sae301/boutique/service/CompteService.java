package iut.nantes.sae301.boutique.service;

import iut.nantes.sae301.boutique.entity.Client;
import iut.nantes.sae301.boutique.entity.Utilisateur;
import iut.nantes.sae301.boutique.formulaire.InscriptionFormulaire;
import iut.nantes.sae301.boutique.repository.ClientRepository;
import iut.nantes.sae301.boutique.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Comptes : inscription (avec consentement RGPD), connexion, profil et droit à l'oubli.
 * Les mots de passe ne sont jamais écrits dans les journaux ni renvoyés aux pages.
 */
@Service
public class CompteService {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /** Empreinte d'un mot de passe aléatoire, utilisée pour égaliser le temps de réponse (voir authentifier). */
    private String empreinteFactice;

    /**
     * Crée un compte client. Les erreurs (champ -> message) sont ajoutées à la map reçue.
     *
     * @return le client créé, ou vide si le formulaire contient des erreurs
     */
    @Transactional
    public Optional<Client> inscrire(InscriptionFormulaire formulaire, Map<String, String> erreurs) {
        erreurs.putAll(formulaire.valider());
        String email = formulaire.getEmail() == null ? "" : formulaire.getEmail().trim().toLowerCase(Locale.ROOT);
        if (!erreurs.containsKey("email") && utilisateurRepository.existsByLogin(email)) {
            erreurs.put("email", "Un compte existe déjà avec cette adresse. Connectez-vous ou utilisez une autre adresse.");
        }
        if (!erreurs.isEmpty()) {
            return Optional.empty();
        }
        Client client = new Client(email, passwordEncoder.encode(formulaire.getMotDePasse()), true,
                formulaire.getNom().trim(), formulaire.getPrenom().trim(),
                formulaire.getTelephone() == null || formulaire.getTelephone().isBlank() ? null : formulaire.getTelephone().trim(),
                formulaire.getAdresse().trim());
        return Optional.of(clientRepository.save(client));
    }

    /**
     * Vérifie un login et un mot de passe.
     * Si le login n'existe pas, on calcule quand même une empreinte BCrypt : le temps de réponse
     * est le même, et un pirate ne peut pas deviner quelles adresses ont un compte.
     */
    @Transactional(readOnly = true)
    public Optional<Utilisateur> authentifier(String login, String motDePasse) {
        if (login == null || motDePasse == null) {
            return Optional.empty();
        }
        Optional<Utilisateur> utilisateur = utilisateurRepository.findByLogin(login.trim().toLowerCase(Locale.ROOT));
        if (utilisateur.isEmpty()) {
            passwordEncoder.matches(motDePasse, empreinteFactice());
            return Optional.empty();
        }
        if (!utilisateur.get().seConnecter(motDePasse, passwordEncoder)) {
            return Optional.empty();
        }
        return utilisateur;
    }

    @Transactional(readOnly = true)
    public Optional<Client> client(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return clientRepository.findById(id);
    }

    /** Nom affiché dans l'en-tête après connexion. */
    public String nomAffiche(Utilisateur utilisateur) {
        if (utilisateur instanceof Client client) {
            return client.getNomAffiche();
        }
        return "Administration";
    }

    /**
     * Met à jour l'adresse et le téléphone du client.
     *
     * @return un message d'erreur, ou null si tout s'est bien passé
     */
    @Transactional
    public String modifierCoordonnees(Long idClient, String adresse, String telephone) {
        Client client = clientRepository.findById(idClient).orElseThrow();
        if (adresse == null || adresse.isBlank() || adresse.length() > 255) {
            return "L'adresse de livraison est obligatoire (255 caractères maximum).";
        }
        if (telephone != null && !telephone.isBlank() && !telephone.trim().matches("[0-9 +.]{6,20}")) {
            return "Le téléphone ne doit contenir que des chiffres, espaces, points ou +.";
        }
        client.setAdresseLivraison(adresse.trim());
        client.setTelephone(telephone == null || telephone.isBlank() ? null : telephone.trim());
        return null;
    }

    /**
     * Droit à l'oubli : après vérification du mot de passe, le compte est anonymisé
     * (Client.anonymiser) ; les commandes restent, sans données personnelles.
     *
     * @return true si le compte a été anonymisé, false si le mot de passe est faux
     */
    @Transactional
    public boolean exercerDroitALOubli(Long idClient, String motDePasse) {
        Client client = clientRepository.findById(idClient).orElseThrow();
        if (!client.seConnecter(motDePasse, passwordEncoder)) {
            return false;
        }
        client.anonymiser(passwordEncoder.encode(UUID.randomUUID().toString()));
        return true;
    }

    private String empreinteFactice() {
        if (empreinteFactice == null) {
            empreinteFactice = passwordEncoder.encode(UUID.randomUUID().toString());
        }
        return empreinteFactice;
    }
}
