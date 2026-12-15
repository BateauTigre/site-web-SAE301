package iut.nantes.sae301.catalogue.config;

import iut.nantes.sae301.catalogue.entity.*;
import iut.nantes.sae301.catalogue.repository.CategorieRepository;
import iut.nantes.sae301.catalogue.repository.DistinctionRepository;
import iut.nantes.sae301.catalogue.repository.JeuRepository;
import iut.nantes.sae301.catalogue.repository.SocieteJeuRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Remplit la base 1 au démarrage (comme le DataSeeder du cours) : catégories, éditeurs,
 * distinctions et jeux de la liste du dossier d'analyse.
 *
 * Les informations viennent de connaissances générales sur ces jeux. Les PRIX sont des prix
 * indicatifs choisis pour la démo (tous À VÉRIFIER). Les autres valeurs incertaines portent
 * le commentaire "À VÉRIFIER".
 *
 * IMPORTANT : l'ordre d'insertion fixe les identifiants (1, 2, 3...). Le DataSeeder du serveur 2
 * s'en sert pour ses commandes de démonstration (ex. Carcassonne = 19). Ajouter les nouveaux jeux
 * à la FIN de la liste.
 */
@Configuration
public class DataSeeder {

    private final Map<String, Categorie> categories = new HashMap<>();
    private final Map<String, SocieteJeu> societes = new HashMap<>();

    @Bean
    CommandLineRunner initCatalogue(JeuRepository jeuRepository, CategorieRepository categorieRepository,
                                    SocieteJeuRepository societeRepository, DistinctionRepository distinctionRepository) {
        return args -> {
            if (jeuRepository.count() > 0) {
                return;
            }
            // Thématiques validées lors de l'entrevue
            for (String libelle : new String[]{"Ambiance", "Plateau", "Coopératif", "Enquête", "Lettres",
                    "Cartes", "Rôle", "Apprentissage", "Incontournables"}) {
                categories.put(libelle, categorieRepository.save(new Categorie(libelle)));
            }
            for (String nom : new String[]{"Hasbro", "Mattel", "Asmodee", "France Cartes", "Dujardin", "Magilano",
                    "Zygomatic", "Lui-même", "Repos Production", "Lucky Duck Games", "Cocktail Games", "Z-Man Games",
                    "Super Meeple", "Libellud", "Iello", "dV Giochi", "Piatnik", "Ravensburger", "Goliath",
                    "Spin Master", "Catch Up Games", "Gigamic", "Osprey Games", "Matagot", "Plan B Games", "Kosmos",
                    "Days of Wonder", "Ludonaute", "Space Cowboys", "Intrafin", "Games Workshop",
                    "Wizards of the Coast", "Cayro", "Éditeur à vérifier"}) {
                societes.put(nom, societeRepository.save(new SocieteJeu(nom)));
            }

            Distinction sdj1995 = distinctionRepository.save(new Distinction("Spiel des Jahres", 1995));
            Distinction sdj1980 = distinctionRepository.save(new Distinction("Spiel des Jahres", 1980));
            Distinction sdj2001 = distinctionRepository.save(new Distinction("Spiel des Jahres", 2001));
            Distinction sdj2004 = distinctionRepository.save(new Distinction("Spiel des Jahres", 2004));
            Distinction sdj2010 = distinctionRepository.save(new Distinction("Spiel des Jahres", 2010));
            Distinction sdj2011 = distinctionRepository.save(new Distinction("Spiel des Jahres", 2011));
            Distinction sdj2015 = distinctionRepository.save(new Distinction("Spiel des Jahres", 2015));
            Distinction sdj2018 = distinctionRepository.save(new Distinction("Spiel des Jahres", 2018));
            Distinction kdj2019 = distinctionRepository.save(new Distinction("Kennerspiel des Jahres", 2019));
            Distinction dsp2017 = distinctionRepository.save(new Distinction("Deutscher Spiele Preis", 2017)); // À VÉRIFIER

            // ---------------------------------------------------------------- incontournables
            Jeu monopoly = jeuRepository.save(jeu("Monopoly", "Hasbro", 29.99, EtatJeu.NEUF, FormatJeu.PLATEAU, 8, 2, 6, 90,
                    "monopoly.svg", 12, "1935-11-05",
                    "Achetez des rues, construisez maisons et hôtels, et ruinez vos adversaires en encaissant leurs loyers.",
                    "Plateau", "Incontournables")); // 1
            jeuRepository.save(jeu("Uno", "Mattel", 9.99, EtatJeu.NEUF, FormatJeu.CARTES, 7, 2, 10, 30,
                    "uno.svg", 25, "1971-01-01",
                    "Posez une carte de la même couleur ou du même chiffre et n'oubliez pas de crier « Uno ! » à votre avant-dernière carte.",
                    "Cartes", "Ambiance", "Incontournables")); // 2
            jeuRepository.save(jeu("Jeu de 52 cartes", "France Cartes", 4.50, EtatJeu.NEUF, FormatJeu.CARTES, 6, 1, 8, 30,
                    "jeu-de-52-cartes.svg", 40, "2010-01-01", // date d'édition À VÉRIFIER
                    "Le jeu classique de 52 cartes et 2 jokers : belote, bataille, solitaire, poker et des dizaines d'autres jeux.",
                    "Cartes", "Incontournables")); // 3
            jeuRepository.save(jeu("Coffret Échecs, Dames et Backgammon", "Cayro", 34.90, EtatJeu.NEUF, FormatJeu.BOIS, 6, 2, 2, 45,
                    "echecs-dames-backgammon.svg", 6, "2015-01-01", // éditeur et date À VÉRIFIER
                    "Un coffret en bois réversible pour jouer aux trois grands classiques à deux joueurs.",
                    "Plateau", "Incontournables")); // 4
            jeuRepository.save(jeu("1000 Bornes", "Dujardin", 19.99, EtatJeu.NEUF, FormatJeu.CARTES, 7, 2, 6, 45,
                    "1000-bornes.svg", 9, "1954-01-01", // âge et nombre de joueurs À VÉRIFIER
                    "La course automobile en cartes : parcourez 1000 bornes en évitant crevaisons, pannes et feux rouges.",
                    "Cartes", "Incontournables")); // 5
            jeuRepository.save(jeu("Yams", "Dujardin", 9.99, EtatJeu.NEUF, FormatJeu.DES, 7, 2, 6, 20,
                    "yams.svg", 15, "1956-01-01", // éditeur, joueurs et date À VÉRIFIER
                    "Cinq dés, trois lancers : réalisez brelan, full, suite ou Yams pour remplir votre feuille de score.",
                    "Apprentissage", "Incontournables")); // 6
            jeuRepository.save(jeu("Scrabble", "Mattel", 34.99, EtatJeu.NEUF, FormatJeu.LETTRES, 10, 2, 4, 90,
                    "scrabble.svg", 7, "1948-01-01",
                    "Formez des mots croisés sur le plateau et placez vos lettres sur les cases qui comptent double ou triple.",
                    "Lettres", "Plateau", "Incontournables")); // 7
            Jeu cluedo = jeuRepository.save(jeu("Cluedo", "Hasbro", 34.99, EtatJeu.NEUF, FormatJeu.PLATEAU, 8, 2, 6, 45,
                    "cluedo.svg", 4, "1949-01-01",
                    "Un meurtre a été commis au manoir : trouvez le coupable, l'arme et la pièce avant les autres enquêteurs.",
                    "Enquête", "Plateau", "Incontournables")); // 8
            jeuRepository.save(jeu("Skyjo", "Magilano", 14.99, EtatJeu.NEUF, FormatJeu.CARTES, 8, 2, 8, 30,
                    "skyjo.svg", 30, "2015-01-01",
                    "Retournez et échangez vos cartes pour finir chaque manche avec le moins de points possible.",
                    "Cartes", "Ambiance", "Incontournables")); // 9
            jeuRepository.save(jeu("Dr Maboule", "Hasbro", 24.99, EtatJeu.NEUF, FormatJeu.PLATEAU, 6, 1, 6, 15,
                    "dr-maboule.svg", 3, "1965-01-01",
                    "Opérez le patient avec la pince sans toucher les bords, sinon son nez s'allume et le buzzer retentit.",
                    "Ambiance", "Incontournables")); // 10
            jeuRepository.save(jeu("Dobble", "Zygomatic", 15.99, EtatJeu.NEUF, FormatJeu.CARTES, 6, 2, 8, 15,
                    "dobble.svg", 22, "2009-01-01",
                    "Entre deux cartes, un seul symbole est commun : soyez le plus rapide à le repérer et à l'annoncer.",
                    "Ambiance", "Cartes", "Incontournables")); // 11
            jeuRepository.save(jeu("Les Loups-garous de Thiercelieux", "Lui-même", 12.99, EtatJeu.NEUF, FormatJeu.CARTES, 10, 8, 18, 30,
                    "loups-garous.svg", 18, "2001-01-01",
                    "Chaque nuit, les loups-garous dévorent un villageois ; chaque jour, le village vote pour démasquer les coupables.",
                    "Rôle", "Ambiance", "Incontournables")); // 12

            // ---------------------------------------------------------------- jeux à 2 joueurs
            jeuRepository.save(jeu("Puissance 4", "Hasbro", 14.99, EtatJeu.NEUF, FormatJeu.PIONS_JETONS, 6, 2, 2, 10,
                    "puissance-4.svg", 14, "1974-01-01",
                    "Alignez quatre jetons de votre couleur, à l'horizontale, à la verticale ou en diagonale.",
                    "Plateau")); // 13
            jeuRepository.save(jeu("Bataille navale", "Hasbro", 19.99, EtatJeu.NEUF, FormatJeu.PLATEAU, 7, 2, 2, 30,
                    "bataille-navale.svg", 8, "1967-01-01", // âge À VÉRIFIER
                    "Cachez votre flotte et coulez celle de l'adversaire en devinant la position de ses navires.",
                    "Plateau")); // 14
            jeuRepository.save(jeu("Mastermind", "Hasbro", 14.99, EtatJeu.NEUF, FormatJeu.PIONS_JETONS, 8, 2, 2, 20,
                    "mastermind.svg", 0, "1970-01-01", // éditeur actuel À VÉRIFIER ; stock 0 = démo "Rupture de stock"
                    "Déduisez la combinaison secrète de couleurs grâce aux indices donnés après chaque essai.",
                    "Plateau", "Apprentissage")); // 15
            Jeu duel = jeuRepository.save(jeu("7 Wonders Duel", "Repos Production", 26.99, EtatJeu.NEUF, FormatJeu.CARTES, 10, 2, 2, 30,
                    "7-wonders-duel.svg", 11, "2015-10-01",
                    "Développez votre civilisation face à un seul adversaire : victoire militaire, scientifique ou civile.",
                    "Cartes", "Plateau")); // 16

            // ---------------------------------------------------------------- à catégoriser (liste du dossier)
            jeuRepository.save(jeu("Dice Throne", "Lucky Duck Games", 49.99, EtatJeu.NEUF, FormatJeu.DES, 8, 2, 6, 30,
                    "dice-throne.svg", 5, "2018-01-01", // éditeur français et thématique À VÉRIFIER
                    "Choisissez un héros aux pouvoirs uniques et affrontez vos adversaires à coups de dés et de cartes.",
                    "Cartes")); // 17
            jeuRepository.save(jeu("Trio", "Cocktail Games", 12.99, EtatJeu.NEUF, FormatJeu.CARTES, 7, 3, 6, 15,
                    "trio.svg", 16, "2021-01-01",
                    "Révélez des cartes chez vous ou chez les autres pour réunir trois cartes identiques.",
                    "Cartes", "Ambiance")); // 18
            Jeu carcassonne = jeuRepository.save(jeu("Carcassonne", "Z-Man Games", 34.99, EtatJeu.NEUF, FormatJeu.TUILES, 7, 2, 5, 35,
                    "carcassonne.svg", 10, "2000-01-01",
                    "Posez des tuiles pour construire villes, routes et abbayes, puis placez vos partisans pour marquer des points.",
                    "Plateau")); // 19
            carcassonne.ajouterDistinction(sdj2001);
            jeuRepository.save(carcassonne);
            Jeu auberges = jeu("Carcassonne – Auberges et Cathédrales", "Z-Man Games", 19.99, EtatJeu.NEUF, FormatJeu.TUILES, 7, 2, 6, 40,
                    "carcassonne-auberges.svg", 4, "2002-01-01",
                    "Première extension de Carcassonne : auberges, cathédrales, grands partisans et un sixième joueur.",
                    "Plateau");
            auberges.definirJeuDeBase(carcassonne);
            jeuRepository.save(auberges); // 20
            jeuRepository.save(jeu("Ark Nova", "Super Meeple", 69.99, EtatJeu.NEUF, FormatJeu.CARTES, 14, 1, 4, 150,
                    "ark-nova.svg", 3, "2021-01-01",
                    "Concevez un zoo moderne, accueillez des animaux et soutenez des projets de conservation.",
                    "Plateau", "Cartes")); // 21
            Jeu dixit = jeuRepository.save(jeu("Dixit", "Libellud", 34.99, EtatJeu.NEUF, FormatJeu.CARTES, 8, 3, 8, 30,
                    "dixit.svg", 9, "2008-01-01",
                    "Le conteur décrit une carte illustrée par un mot ou une phrase ; les autres doivent la retrouver.",
                    "Ambiance")); // 22
            dixit.ajouterDistinction(sdj2010);
            jeuRepository.save(dixit);
            jeuRepository.save(jeu("When I Dream", "Repos Production", 29.99, EtatJeu.NEUF, FormatJeu.CARTES, 8, 4, 10, 30,
                    "when-i-dream.svg", 6, "2016-01-01",
                    "Le rêveur, yeux bandés, devine des mots grâce aux indices de bons esprits, de croque-mitaines et de marchands de sable.",
                    "Ambiance", "Rôle")); // 23
            jeuRepository.save(jeu("Crack List", "Éditeur à vérifier", 19.99, EtatJeu.NEUF, FormatJeu.CARTES, 12, 4, 8, 20,
                    "crack-list.svg", 8, "2021-01-01", // éditeur, âge, joueurs et date À VÉRIFIER
                    "Pariez sur le nombre de réponses que vous pouvez citer sur un thème, puis tenez votre pari.",
                    "Ambiance", "Lettres")); // 24
            jeuRepository.save(jeu("Time Bomb", "Iello", 12.99, EtatJeu.NEUF, FormatJeu.CARTES, 10, 4, 8, 15,
                    "time-bomb.svg", 2, "2016-01-01", // éditeur français À VÉRIFIER
                    "L'équipe de Sherlock doit désamorcer la bombe avant que l'équipe de Moriarty ne la fasse exploser.",
                    "Rôle", "Cartes")); // 25
            jeuRepository.save(jeu("Bang!", "dV Giochi", 19.99, EtatJeu.NEUF, FormatJeu.CARTES, 8, 4, 7, 40,
                    "bang.svg", 7, "2002-01-01",
                    "Shérif, adjoints, hors-la-loi et renégat s'affrontent dans un duel de cartes au Far West.",
                    "Rôle", "Cartes", "Ambiance")); // 26
            jeuRepository.save(jeu("Tic Tac Boum", "Piatnik", 29.99, EtatJeu.NEUF, FormatJeu.CARTES, 12, 2, 12, 20,
                    "tic-tac-boum.svg", 6, "1997-01-01", // âge et date À VÉRIFIER
                    "Trouvez un mot contenant la syllabe imposée et passez vite la bombe avant qu'elle n'explose.",
                    "Ambiance", "Lettres")); // 27
            jeuRepository.save(jeu("Croque Carotte", "Ravensburger", 29.99, EtatJeu.NEUF, FormatJeu.PLATEAU, 4, 2, 4, 20,
                    "croque-carotte.svg", 5, "1999-01-01", // date À VÉRIFIER
                    "Faites grimper vos lapins jusqu'à la carotte, mais attention aux trous qui s'ouvrent quand on la tourne.",
                    "Plateau", "Apprentissage")); // 28
            jeuRepository.save(jeu("SOS Ouistiti", "Mattel", 24.99, EtatJeu.NEUF, FormatJeu.PIONS_JETONS, 5, 2, 4, 15,
                    "sos-ouistiti.svg", 9, "1967-01-01", // date À VÉRIFIER
                    "Retirez les bâtonnets un par un sans faire tomber les singes perchés dans l'arbre.",
                    "Ambiance", "Apprentissage")); // 29
            jeuRepository.save(jeu("Triominos", "Goliath", 24.99, EtatJeu.NEUF, FormatJeu.TUILES, 6, 2, 6, 30,
                    "triominos.svg", 7, "1965-01-01", // date À VÉRIFIER
                    "Des dominos triangulaires : associez les chiffres des trois côtés pour marquer un maximum de points.",
                    "Plateau", "Apprentissage")); // 30
            Jeu rummikub = jeuRepository.save(jeu("Rummikub", "Hasbro", 29.99, EtatJeu.NEUF, FormatJeu.TUILES, 8, 2, 4, 60,
                    "rummikub.svg", 10, "1977-01-01", // éditeur français et date À VÉRIFIER
                    "Formez des suites et des séries de tuiles numérotées et réorganisez celles de la table pour vous débarrasser des vôtres.",
                    "Plateau", "Incontournables")); // 31
            rummikub.ajouterDistinction(sdj1980);
            jeuRepository.save(rummikub);
            jeuRepository.save(jeu("Taxi Folie", "Éditeur à vérifier", 19.99, EtatJeu.NEUF, FormatJeu.PLATEAU, 5, 2, 4, 20,
                    "taxi-folie.svg", 4, "2020-01-01", // TOUTES les informations de ce jeu sont À VÉRIFIER
                    "Jeu de parcours pour enfants (description à compléter par l'équipe).",
                    "Apprentissage")); // 32
            jeuRepository.save(jeu("Devine Tête", "Spin Master", 19.99, EtatJeu.NEUF, FormatJeu.CARTES, 7, 2, 6, 20,
                    "devine-tete.svg", 12, "2010-01-01", // éditeur et date À VÉRIFIER
                    "Une carte sur le front, vous posez des questions fermées pour deviner qui ou quoi vous êtes.",
                    "Ambiance")); // 33
            jeuRepository.save(jeu("Top Ten", "Cocktail Games", 19.99, EtatJeu.NEUF, FormatJeu.CARTES, 14, 4, 9, 30,
                    "top-ten.svg", 13, "2020-01-01",
                    "Chacun reçoit un chiffre secret de 1 à 10 et doit l'exprimer par une réponse : à l'équipe de les remettre dans l'ordre.",
                    "Ambiance", "Coopératif")); // 34
            jeuRepository.save(jeu("Flip 7", "Catch Up Games", 12.99, EtatJeu.NEUF, FormatJeu.CARTES, 8, 3, 18, 20,
                    "flip-7.svg", 20, "2024-01-01", // éditeur français et joueurs À VÉRIFIER
                    "Retournez des cartes une à une sans tomber sur un doublon : sept cartes différentes et vous raflez le bonus.",
                    "Cartes", "Ambiance")); // 35
            jeuRepository.save(jeu("Jungle Speed", "Asmodee", 24.99, EtatJeu.NEUF, FormatJeu.CARTES, 7, 2, 10, 15,
                    "jungle-speed.svg", 11, "1997-01-01",
                    "Quand deux symboles identiques apparaissent, soyez le premier à attraper le totem.",
                    "Ambiance", "Cartes")); // 36
            jeuRepository.save(jeu("Contrario", "Cocktail Games", 19.99, EtatJeu.NEUF, FormatJeu.CARTES, 12, 3, 12, 30,
                    "contrario.svg", 5, "2010-01-01", // éditeur, joueurs et date À VÉRIFIER
                    "Retrouvez des expressions célèbres à partir de leur contraire : « La nuit tombe » devient « Le jour se lève ».",
                    "Lettres", "Ambiance")); // 37
            jeuRepository.save(jeu("Galèrapagos", "Gigamic", 19.99, EtatJeu.NEUF, FormatJeu.CARTES, 10, 3, 12, 20,
                    "galerapagos.svg", 15, "2017-01-01",
                    "Naufragés sur une île, coopérez pour construire un radeau… tant qu'il reste assez d'eau et de vivres pour tous.",
                    "Coopératif", "Rôle", "Ambiance")); // 38
            jeuRepository.save(jeu("Esquissé ?", "Gigamic", 29.99, EtatJeu.NEUF, FormatJeu.CARTES, 12, 4, 8, 30,
                    "esquisse.svg", 6, "2009-01-01", // date À VÉRIFIER
                    "Le téléphone arabe du dessin : chacun dessine ce qu'il lit et décrit ce qu'il voit, avec des résultats inattendus.",
                    "Ambiance")); // 39
            jeuRepository.save(jeu("Miro Bolo", "Éditeur à vérifier", 19.99, EtatJeu.NEUF, FormatJeu.CARTES, 6, 2, 6, 20,
                    "miro-bolo.svg", 4, "2020-01-01", // TOUTES les informations de ce jeu sont À VÉRIFIER
                    "Jeu d'ambiance (description à compléter par l'équipe).",
                    "Ambiance")); // 40
            jeuRepository.save(jeu("Time's Up! Party", "Repos Production", 24.99, EtatJeu.NEUF, FormatJeu.CARTES, 12, 4, 12, 45,
                    "times-up.svg", 9, "2008-01-01", // date de l'édition À VÉRIFIER
                    "Faites deviner des noms célèbres : d'abord avec autant de mots que vous voulez, puis un seul mot, puis en mimant.",
                    "Ambiance")); // 41
            jeuRepository.save(jeu("Cryptid", "Osprey Games", 34.99, EtatJeu.NEUF, FormatJeu.TUILES, 10, 3, 5, 45,
                    "cryptid.svg", 4, "2018-01-01", // éditeur français À VÉRIFIER
                    "Chaque joueur détient un indice sur l'habitat d'une créature mystérieuse : soyez le premier à la localiser.",
                    "Enquête")); // 42
            Jeu wingspan = jeuRepository.save(jeu("Wingspan", "Matagot", 59.99, EtatJeu.NEUF, FormatJeu.CARTES, 10, 1, 5, 60,
                    "wingspan.svg", 6, "2019-01-01",
                    "Attirez les plus beaux oiseaux dans vos réserves naturelles et enchaînez leurs pouvoirs.",
                    "Plateau", "Cartes")); // 43
            wingspan.ajouterDistinction(kdj2019);
            jeuRepository.save(wingspan);
            Jeu qwirkle = jeuRepository.save(jeu("Qwirkle", "Iello", 34.99, EtatJeu.NEUF, FormatJeu.BOIS, 6, 2, 4, 45,
                    "qwirkle.svg", 8, "2006-01-01", // éditeur français À VÉRIFIER
                    "Alignez des tuiles en bois de même couleur ou de même forme pour marquer des points.",
                    "Plateau", "Apprentissage")); // 44
            qwirkle.ajouterDistinction(sdj2011);
            jeuRepository.save(qwirkle);
            jeuRepository.save(jeu("Blokus", "Mattel", 29.99, EtatJeu.NEUF, FormatJeu.PIONS_JETONS, 7, 2, 4, 30,
                    "blokus.svg", 10, "2000-01-01",
                    "Placez vos pièces en les faisant se toucher seulement par les coins et bloquez le passage des autres.",
                    "Plateau", "Apprentissage")); // 45
            jeuRepository.save(jeu("Quoridor", "Gigamic", 34.99, EtatJeu.NEUF, FormatJeu.BOIS, 8, 2, 4, 15,
                    "quoridor.svg", 5, "1997-01-01",
                    "Atteignez le bord opposé du plateau en premier, en posant des barrières pour ralentir vos adversaires.",
                    "Plateau")); // 46
            Jeu azul = jeuRepository.save(jeu("Azul", "Plan B Games", 39.99, EtatJeu.NEUF, FormatJeu.TUILES, 8, 2, 4, 40,
                    "azul.svg", 12, "2017-01-01",
                    "Choisissez des carreaux de faïence et décorez le mur du palais royal en évitant le gaspillage.",
                    "Plateau")); // 47
            azul.ajouterDistinction(sdj2018);
            jeuRepository.save(azul);
            Jeu catan = jeuRepository.save(jeu("Catan", "Kosmos", 44.99, EtatJeu.NEUF, FormatJeu.TUILES, 10, 3, 4, 75,
                    "catan.svg", 8, "1995-01-01",
                    "Récoltez et échangez des ressources pour bâtir routes, colonies et villes sur l'île de Catan.",
                    "Plateau", "Incontournables")); // 48
            catan.ajouterDistinction(sdj1995);
            jeuRepository.save(catan);
            Jeu marins = jeu("Catan – Marins", "Kosmos", 39.99, EtatJeu.NEUF, FormatJeu.TUILES, 10, 3, 4, 90,
                    "catan-marins.svg", 3, "1997-01-01",
                    "Extension de Catan : construisez des bateaux et partez explorer de nouvelles îles.",
                    "Plateau");
            marins.definirJeuDeBase(catan);
            jeuRepository.save(marins); // 49
            Jeu aventuriers = jeuRepository.save(jeu("Les Aventuriers du Rail", "Days of Wonder", 44.99, EtatJeu.NEUF, FormatJeu.PLATEAU, 8, 2, 5, 60,
                    "aventuriers-du-rail.svg", 9, "2004-01-01",
                    "Collectionnez des cartes wagons et prenez possession des lignes de chemin de fer pour relier les villes de vos billets.",
                    "Plateau", "Incontournables")); // 50
            aventuriers.ajouterDistinction(sdj2004);
            jeuRepository.save(aventuriers);
            Jeu colt = jeuRepository.save(jeu("Colt Express", "Ludonaute", 29.99, EtatJeu.NEUF, FormatJeu.CARTES, 10, 2, 6, 40,
                    "colt-express.svg", 7, "2014-01-01",
                    "Bandits du Far West, programmez vos actions pour dévaliser les passagers d'un train en 3D.",
                    "Ambiance", "Plateau")); // 51
            colt.ajouterDistinction(sdj2015);
            jeuRepository.save(colt);
            jeuRepository.save(jeu("Abalone", "Asmodee", 34.99, EtatJeu.NEUF, FormatJeu.PIONS_JETONS, 7, 2, 2, 30,
                    "abalone.svg", 4, "1987-01-01",
                    "Poussez les billes adverses hors du plateau hexagonal : la première à en sortir six gagne.",
                    "Plateau")); // 52
            jeuRepository.save(jeu("Othello", "Mattel", 24.99, EtatJeu.NEUF, FormatJeu.PIONS_JETONS, 7, 2, 2, 30,
                    "othello.svg", 6, "1971-01-01", // éditeur actuel À VÉRIFIER
                    "Encadrez les pions adverses pour les retourner à votre couleur.",
                    "Plateau")); // 53
            Jeu unlock = jeuRepository.save(jeu("Unlock! Escape Adventures", "Space Cowboys", 29.99, EtatJeu.NEUF, FormatJeu.CARTES, 10, 1, 6, 60,
                    "unlock.svg", 8, "2017-01-01",
                    "Un escape game en cartes : fouillez les pièces, combinez les objets et résolvez les énigmes en une heure.",
                    "Enquête", "Coopératif")); // 54
            Jeu mythic = jeu("Unlock! Mythic Adventures", "Space Cowboys", 29.99, EtatJeu.NEUF, FormatJeu.CARTES, 10, 1, 6, 60,
                    "unlock-mythic.svg", 2, "2018-01-01", // date À VÉRIFIER
                    "Trois nouvelles aventures Unlock! inspirées des mythes et légendes.",
                    "Enquête", "Coopératif");
            mythic.definirJeuDeBase(unlock);
            jeuRepository.save(mythic); // 55
            Jeu mars = jeuRepository.save(jeu("Terraforming Mars", "Intrafin", 54.99, EtatJeu.NEUF, FormatJeu.CARTES, 12, 1, 5, 120,
                    "terraforming-mars.svg", 5, "2016-01-01",
                    "Des corporations rivalisent pour rendre Mars habitable : température, oxygène et océans.",
                    "Plateau", "Cartes")); // 56
            mars.ajouterDistinction(dsp2017);
            jeuRepository.save(mars);
            jeuRepository.save(jeu("Warhammer 40,000 – Kit d'initiation", "Games Workshop", 69.99, EtatJeu.NEUF, FormatJeu.FIGURINES, 12, 2, 2, 90,
                    "warhammer.svg", 3, "2023-01-01", // contenu exact de la boîte et date À VÉRIFIER
                    "Assemblez et peignez vos figurines, puis affrontez-vous sur le champ de bataille du 41e millénaire.",
                    "Rôle", "Plateau")); // 57
            jeuRepository.save(jeu("Donjons & Dragons – Kit d'initiation", "Wizards of the Coast", 24.99, EtatJeu.NEUF, FormatJeu.DES, 12, 2, 6, 180,
                    "donjons-et-dragons.svg", 6, "2014-01-01", // édition et date À VÉRIFIER
                    "Le jeu de rôle de référence : un maître du jeu raconte, les joueurs incarnent des héros et lancent les dés.",
                    "Rôle")); // 58

            // ---------------------------------------------------------------- exemplaires d'occasion
            // Même titre, autre ligne de stock : l'état est rattaché au stock (décision de l'entrevue).
            jeuRepository.save(occasion(catan, 27.00, 2, "Boîte légèrement usée, complet."));                       // 59
            jeuRepository.save(occasion(monopoly, 15.00, 1, "Plateau en bon état, billets complets."));              // 60
            jeuRepository.save(occasion(dixit, 20.00, 3, "Cartes en très bon état."));                                // 61
            jeuRepository.save(occasion(cluedo, 18.00, 0, "Édition ancienne, complète."));                           // 62
            jeuRepository.save(occasion(duel, 16.00, 2, "Comme neuf, joué deux fois."));                             // 63
        };
    }

    /** Fabrique un jeu neuf (ou d'occasion) avec sa société et ses catégories. */
    private Jeu jeu(String titre, String societe, double prix, EtatJeu etat, FormatJeu format, int age,
                    int joueursMin, int joueursMax, int duree, String image, int stock, String dateParution,
                    String description, String... libellesCategories) {
        Jeu jeu = new Jeu(titre, description, prix, etat, format, age, joueursMin, joueursMax, duree,
                image, stock, LocalDate.parse(dateParution), societes.get(societe));
        for (String libelle : libellesCategories) {
            jeu.ajouterCategorie(categories.get(libelle));
        }
        return jeu;
    }

    /** Copie d'un jeu neuf en version d'occasion : mêmes informations, autre prix, autre stock. */
    private Jeu occasion(Jeu neuf, double prix, int stock, String remarque) {
        Jeu jeu = new Jeu(neuf.getTitre(), neuf.getDescription() + " Exemplaire d'occasion : " + remarque, prix,
                EtatJeu.OCCASION, neuf.getFormat(), neuf.getAgeMinimum(), neuf.getNbJoueursMin(), neuf.getNbJoueursMax(),
                neuf.getDureePartie(), neuf.getNomImage(), stock, neuf.getDateParution(), neuf.getSociete());
        for (Categorie categorie : neuf.getCategories()) {
            jeu.ajouterCategorie(categorie);
        }
        for (Distinction distinction : neuf.getDistinctions()) {
            jeu.ajouterDistinction(distinction);
        }
        return jeu;
    }
}
