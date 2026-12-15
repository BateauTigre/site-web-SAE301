package iut.nantes.sae301.boutique.config;

import iut.nantes.sae301.boutique.entity.*;
import iut.nantes.sae301.boutique.recompense.RecompenseFactory;
import iut.nantes.sae301.boutique.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

/**
 * Données de démonstration du SERVEUR 2 (même principe que le DataSeeder du cours) :
 * un administrateur, deux clients, quelques commandes, avis et fiches de don.
 *
 * Les identifiants (idJeu) des commandes correspondent aux jeux créés par le DataSeeder du serveur 1
 * (19 = Carcassonne, 11 = Dobble, 47 = Azul, 9 = Skyjo, 22 = Dixit, 12 = Loups-garous).
 * Ces commandes de démonstration n'ont pas retiré de stock sur le serveur 1 : elles servent
 * seulement à remplir l'historique, le tableau de bord et à autoriser les avis.
 *
 * Comptes (à recopier dans le README) :
 *  - admin@ludotheque-sae301.fr / Admin2026!
 *  - camille.martin@exemple.fr / Client2026!
 *  - lucas.bernard@exemple.fr  / Client2026!
 */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner initBoutique(UtilisateurRepository utilisateurRepository, ClientRepository clientRepository,
                                   AdministrateurRepository administrateurRepository,
                                   CommandeRepository commandeRepository, AvisRepository avisRepository,
                                   FicheDonRepository ficheDonRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (utilisateurRepository.count() > 0) {
                return;
            }
            Administrateur admin = administrateurRepository.save(
                    new Administrateur("admin@ludotheque-sae301.fr", passwordEncoder.encode("Admin2026!")));

            String mdpClient = passwordEncoder.encode("Client2026!");
            Client camille = new Client("camille.martin@exemple.fr", mdpClient, true, "Martin", "Camille",
                    "06 12 34 56 78", "12 rue de la Fosse, 44000 Nantes");
            Client lucas = new Client("lucas.bernard@exemple.fr", mdpClient, true, "Bernard", "Lucas",
                    null, "3 allée des Tanneurs, 44100 Nantes");
            clientRepository.save(camille);
            clientRepository.save(lucas);

            // --- Commandes passées (prix et titres copiés au moment de l'achat) ---
            Commande c1 = commande("CMD-DEMO-000001", camille, LocalDateTime.now().minusDays(40));
            c1.ajouterLigne(new LigneCommande(19L, "Carcassonne", 34.99, 1));
            c1.ajouterLigne(new LigneCommande(11L, "Dobble", 15.99, 1));
            payer(c1);
            c1.changerStatut(StatutCommande.EXPEDIEE);
            commandeRepository.save(c1);

            Commande c2 = commande("CMD-DEMO-000002", camille, LocalDateTime.now().minusDays(8));
            c2.ajouterLigne(new LigneCommande(47L, "Azul", 39.99, 1));
            payer(c2);
            commandeRepository.save(c2);

            Commande c3 = commande("CMD-DEMO-000003", lucas, LocalDateTime.now().minusDays(25));
            c3.ajouterLigne(new LigneCommande(9L, "Skyjo", 14.99, 2));
            c3.ajouterLigne(new LigneCommande(22L, "Dixit", 34.99, 1));
            payer(c3);
            c3.changerStatut(StatutCommande.EXPEDIEE);
            commandeRepository.save(c3);

            Commande c4 = commande("CMD-DEMO-000004", lucas, LocalDateTime.now().minusDays(2));
            c4.ajouterLigne(new LigneCommande(12L, "Les Loups-garous de Thiercelieux", 12.99, 1));
            payer(c4);
            commandeRepository.save(c4);

            // Points des commandes + points "historiques" pour pouvoir tester les deux paliers :
            // Camille atteint le palier 2000 (≈ 2 600 points), Lucas le palier 5000 (≈ 5 200 points).
            camille.ajouterPoints(c1.getPointsGagnes() + c2.getPointsGagnes());
            camille.ajouterPoints(2600 - camille.getPointsFidelite());
            lucas.ajouterPoints(c3.getPointsGagnes() + c4.getPointsGagnes());
            lucas.ajouterPoints(5200 - lucas.getPointsFidelite());

            // --- Avis (seulement sur des jeux achetés) ---
            avisRepository.save(new Avis(camille, 19L, 5, "Parties rapides, on en refait une tout de suite."));
            avisRepository.save(new Avis(lucas, 22L, 4, "Superbes illustrations, idéal en famille."));
            avisRepository.save(new Avis(lucas, 9L, 5, "Facile à expliquer, tout le monde accroche."));

            // --- Fiches de don, une par étape du circuit ---
            FicheDon deposee = new FicheDon("Codenames", "Iello", EtatDon.EXCELLENT, 22.0, true, null,
                    "Boîte un peu marquée, cartes comme neuves.", "DON-DEMO-000001");
            camille.deposerFicheDon(deposee);
            ficheDonRepository.save(deposee);

            FicheDon enControle = new FicheDon("Pandemic", "Z-Man Games", EtatDon.BON, 40.0, false,
                    "Il manque 2 cubes de maladie bleus.", null, "DON-DEMO-000002");
            lucas.deposerFicheDon(enControle);
            enControle.changerStatut(StatutDon.EN_CONTROLE);
            enControle.setControleur(admin);
            ficheDonRepository.save(enControle);

            // Don déjà validé : la contrepartie est calculée par la stratégie choisie par la fabrique.
            FicheDon validee = new FicheDon("Splendor", "Space Cowboys", EtatDon.EXCELLENT, 35.0, true, null,
                    null, "DON-DEMO-000003");
            camille.deposerFicheDon(validee);
            validee.changerStatut(StatutDon.EN_CONTROLE);
            validee.changerStatut(StatutDon.VALIDE);
            validee.setPrixValide(30.0);
            validee.setContrepartie(RecompenseFactory.fabrique(validee).calculerPoints(validee, 30.0));
            validee.setControleur(admin);
            ficheDonRepository.save(validee);

            clientRepository.save(camille);
            clientRepository.save(lucas);
        };
    }

    private Commande commande(String numero, Client client, LocalDateTime date) {
        Commande commande = new Commande(numero, client, client.getAdresseLivraison());
        commande.setDateCommande(date);
        return commande;
    }

    /** Paiement de démonstration : montant calculé, statut PAYEE, points gagnés notés sur la commande. */
    private void payer(Commande commande) {
        commande.calculerMontantTotal();
        commande.changerStatut(StatutCommande.PAYEE);
        commande.setPointsGagnes(commande.calculerPointsGagnes());
    }
}
