# Résumé précis du dossier d'analyse SAE 3.01 (à lire par Claude Code)

Source : SAE_3_01.pdf, le dossier de l'équipe (analyse R3.03, conception détaillée R3.04). Ce résumé reprend ce que le PDF dit, sans rien ajouter. Les points que le PDF laisse ouverts sont signalés par « À CLARIFIER ». Priorités : FE = essentielle, FN = nécessaire, FI = importante, AM = amélioration majeure, Am = amélioration mineure.

## 1. Le projet en bref

- Application web dynamique de **vente en ligne de jeux de société** (le brouillon initial parlait de produits électroniques : c'est abandonné, le sujet retenu est les jeux de société).
- Clients fictifs : CUSSONNEAU Maeva et GOUBILL Arthur (fondateurs de la boutique). Analystes : HUBERT Matthew et WAFFAING K. Franck. Équipe de 4 étudiants selon le dossier.
- Démarche itérative et incrémentale (Unified Process).
- Technologies citées : **Java 21, Spring Boot (MVC), SGBD relationnel (MariaDB), Tomcat, conteneurs fournis, Git privé**.
- Conception objet : **design patterns explicites** (voir §9).
- Dates : soutenance R3.04 le 17 déc. 2026, soutenance R3.03 le 18 déc. 2026, rendu final (application, documentation, présentation) en S1, janvier 2027.

## 2. Contraintes générales

| Contrainte | Valeur |
|---|---|
| Budget | 3 500 € (plafond strict 5 000 €) |
| Architecture | **2 serveurs communicants**, chacun avec sa propre base : Serveur 1 = Catalogue/Stocks (BD 1), Serveur 2 = Front-Office/Commandes (BD 2 : clients, authentification, commandes) |
| Concurrence des stocks | transactions SQL : `FOR UPDATE`, `COMMIT`, `ROLLBACK` |
| Droit | droit français + RGPD : consentement explicite à l'inscription, droit à l'oubli, mots de passe hachés |
| Non fonctionnel | calendrier, coût, opérations en parallèle, fiabilité, mobilité (usage mobile), performance (temps de réponse) |

Points de réflexion tranchés par le dossier :
- Spring Boot masque Singleton et DAO/Repository : utiliser ceux de Spring et les **citer**, et implémenter à la main les autres patterns (Strategy, Composite, Factory, Observer, etc.).
- Une commande lie un client (S2) et un jeu (S1) : **pas de clé étrangère SQL inter-serveurs**. Solution : isoler les domaines et gérer le stock **via une API**.
- Performance : latence réseau entre serveurs, donc **appels limités entre les serveurs**.
- Question restée ouverte dans le dossier : 1 application Spring Boot avec 2 DataSources, ou 2 applications Spring Boot qui communiquent par API REST. À CLARIFIER avec l'équipe.

## 3. Acteurs et droits

| Acteur | Droits |
|---|---|
| Visiteur (anonyme) | consulter le catalogue, filtrer, gérer un panier (session), s'inscrire, se connecter. A un consentement cookies (`consentementCookies`) |
| Client authentifié | tout ce que fait le visiteur + commander, payer (simulé), historique des commandes, dons, avis |
| Administrateur | interface **isolée et sécurisée par rôle** : stocks, seuils d'alerte, catalogue, prix, dons, analytique |
| Système (S1/S2) | réservation atomique du stock, alertes automatiques |

Mise en œuvre : session HTTP (`HttpSession`), persistance en base, cookie de mémorisation, **connexion obligatoire avant paiement**. Dans le diagramme de cas d'utilisation, Client et Admin héritent de Visiteur ; commander, déposer un don, gérer le stock et valider un don incluent l'authentification.

## 4. Besoins par priorité

**FE (essentielles)**
1. Consultation du catalogue et des fiches jeux : affichage dynamique des descriptions, prix, visuels. La fiche montre description, nombre de joueurs, âge, prix, stock, avis.
2. Panier d'achat : ajout, modification de quantité, suppression, conservé en session HTTP (visiteur ou client).
3. Inscription et authentification : compte avec consentement RGPD, connexion sécurisée, cookie de mémorisation.
4. Redirection vers la connexion avant paiement (identification obligatoire pour commander).
5. Validation de commande et paiement simulé : clôture du panier, génération du numéro de commande, passage à l'interface de paiement.
6. Réservation atomique du stock (S2 vers S1) : pas de survente en accès concurrents.

**FN (nécessaires)**
1. Espace administration : réapprovisionnement, modification des seuils d'alerte et des prix.
2. Filtrage multicritère (âge, nombre de joueurs, thème).
3. Distinction Neuf / Occasion, état rattaché au stock en base.
4. Historique des commandes : registre personnel + récapitulatifs de facturation.
5. Alertes de stock critique : rapport ou notification automatique sous un seuil.

**FI (importantes)**
1. Bouton de connexion dès la page d'accueil.
2. Jeux en tendance / nouveautés sur l'accueil (« algorithme efficace »).
3. Dépôt d'une fiche de don de jeu.
4. Validation et rétribution des dons (contrôle des colis, crédit de la contrepartie).

**AM / Am (améliorations)**
- AM : affichage dynamique du stock restant (« Plus que X exemplaires » ou « Rupture de stock »).
- AM : tableau de bord analytique des ventes (volumes vendus, catégories phares, valeur du stock). Le diagramme d'activités ajoute : période et filtres choisis par l'admin, chiffre d'affaires, panier moyen, volumes par statut, dons reçus/validés/contreparties, ruptures et alertes de seuil ; export CSV / PDF du rapport.
- Am : avis et notes /5 avec commentaire, après réception d'une commande.

## 5. Catalogue et filtres (décisions validées)

- **Âge** : Petite enfance, 3+, 6+, 12+, 16+, 18+. Filtre par **seuil minimum**.
- **Nombre de joueurs** : double curseur (min-max) ; les sélections citées sont seul, 2, 3, etc.
- **Thématiques** : Ambiance, Plateau, Coopératif, Enquête, Lettres, Cartes, Rôle, Apprentissage, Incontournables (la liste initiale parlait aussi de cartes à collectionner).
- **Date de parution** : tri récent vers ancien, et filtre par date.
- **État** : cases à cocher Neuf / Occasion, selon le stock disponible.
- Le diagramme d'activités « Filtrage du catalogue » : l'utilisateur choisit les critères, le site vérifie leur validité (message d'erreur sinon), le serveur renvoie les jeux, le site affiche la liste ou « Aucun jeu ne correspond », puis on peut modifier les filtres.
- Consultation du catalogue : si le serveur ne répond pas, **afficher un message d'erreur** (pas de plantage).
- Critères de classement évoqués : âge, temps de jeu moyen, nombre de joueurs.

## 6. Stock

- Neuf / Occasion est une propriété du **stock** : un même jeu peut exister dans les deux états.
- Visibilité : mention « Stock limité (qté) » ou « Rupture de stock ». Le **chiffre exact est masqué** au visiteur pour raison commerciale, **sauf sous un seuil (< 5)** où on affiche « Plus que X exemplaires ».
- Alerte de stock critique : le rapport de conception fixe `SEUIL_ALERTE = 5` (constante de classe) et l'admin peut modifier le seuil (`modifierSeuilAlerte`). Quand une réservation fait passer le stock sous le seuil, `Jeu.notifier()` prévient les observateurs, dont `AlerteStockCritique`, qui avertit les administrateurs.
- Pas de garantie sur les produits. Attributs utiles d'un jeu : société productrice (référence), prix.

## 7. Fidélité et dons

**Fidélité (version finale validée)** : système simplifié par paliers, **lié aux commandes payées**, sans dépassement de marge. Dernière version chiffrée du dossier : 10 points par euro dépensé ; 2 000 points = 10 € de réduction sur le prochain panier ; 5 000 points = 40 € de réduction ; les points dépensés sont supprimés ; pas de date de péremption ; pas de transfert de points. Les cartes cadeaux sont « à clarifier » (proposées comme alternative puis citées parmi les options rejetées) : ne pas les implémenter.

**Rejeté ou impossible** : location de jeux (trop complexe : dépôts de garantie, assurance), transfert de points entre clients (fraude), déductions en cascade, démo jouable du jeu.

**Dons de jeux (circuit en 4 étapes, validé)**
1. Le client authentifié remplit une fiche : titre, éditeur/genre, état estimé, prix d'achat, complet/incomplet, pièces manquantes, description, photos.
2. Une étiquette de suivi interne est générée et le jeu est envoyé à la boutique.
3. L'administrateur réceptionne, fait l'inventaire des composants, vérifie conformité et jouabilité.
4. Conclusion : jeu complet et conforme = don validé, points de fidélité (50 % du prix validé selon la version initiale) ; incomplet mais valorisable = points de compensation, **montant fixe de 50 points** ; refus = aucune contrepartie.

Statuts d'un don : DEPOSE, EN_CONTROLE, VALIDE, REFUSE. À CLARIFIER : comment convertir « 50 % du prix validé » en points (euros ou points).

## 8. Images et catalogue de départ

- Les images des jeux sont des **fichiers dans un dossier** (ex. `../images/jeux/`). La table `jeu` ne garde que le nom du fichier (ex. `unlock.jpg`). Spring Boot les sert directement et le navigateur les met en cache.
- Dossier `uploads/` pour les dons / jeux d'occasion déposés par des clients. À l'upload : renommer chaque fichier avec un **UUID**, limiter la taille (5 à 10 Mo), n'accepter que **jpg/png/webp**, limiter le nombre d'images (point à citer pour sécurité et performance).
- Alimentation du catalogue : incontournables, nouveautés, jeux phares (jeu de l'année, game awards), extensions (ex. pour Unlock).
- Incontournables : Monopoly, Uno, jeu de 52 cartes, échecs/dames/backgammon, 1000 Bornes, Yams, Scrabble, Cluedo, Skyjo, Dr Maboule, Dobble, Loup-garou de Thiercelieux.
- Jeux à 2 joueurs : Puissance 4, Bataille navale, Mastermind, 7 Wonders Duel.
- À catégoriser : Dice Throne, Trio, Carcassonne, Ark Nova, Dixit, When I Dream, Crack List, Time Bomb, Bang, Tic Tac Boom, Croque Carotte, SOS Ouistiti, Triomino, Rummikub, Taxi Folie, Devine Tête, Top 10, Flip 7, Jungle Speed, Contrario, Galèrapagos, Esquissé, Miro Bolo, Time's Up, Cryptid, Wingspan, Qwirkle, Blocus, Corridor, Azul, Catan, Les Aventuriers du Rail, Colt Express, Abalone, Othello, Unlock, Terraforming Mars, Warhammer, D&D.

## 9. Modèle objet (diagramme de conception détaillée)

**Enums** : EtatJeu (NEUF, OCCASION) ; FormatJeu (PLATEAU, CARTES, DES, TUILES, FIGURINES, PIONS_JETONS, BOIS ; le rapport en cite 8 en ajoutant LETTRES) ; EtatDon (EXCELLENT, BON, MAUVAIS) ; StatutCommande (EN_COURS, PAYEE, EXPEDIEE, ANNULEE) ; StatutDon (DEPOSE, EN_CONTROLE, VALIDE, REFUSE).

**Utilisateurs**
- `Utilisateur` (abstraite) : id, login, password, dateInscription, consentementRgpd ; seConnecter, seDeconnecter, getId, getLogin.
- `Client` : nom, prenom, telephone, adresseLivraison, pointsFidelite ; validerPanier():Commande, consulterHistorique(), deposerFicheDon(...), ajouterPoints, utiliserPoints (refuse un solde négatif), anonymiser(), getPointsFidelite.
- `Administrateur` : reapprovisionner(jeu, quantite), modifierPrix(jeu, prix), modifierSeuilAlerte(alerte, seuil), validerDon(fiche, prixValide), refuserDon(fiche). Il utilise des services et ne contient pas la logique (éviter le « God Object »).

**Catalogue et stock**
- `Jeu` : idJeu, titre, description, prix, etat, format, ageMinimum, nbJoueursMin, nbJoueursMax, nomImage, quantiteStock, dateParution ; reserver(quantite):Boolean (vérifie le stock puis décrémente et notifie), reapprovisionner, modifierPrix, estEnRupture, ajouterObservateur, retirerObservateur, notifier, accesseurs (getTitre, getPrix, getFormat, getAgeMinimum, getCategories…).
- `SocieteJeu` (idSociete, nom) : un jeu est édité par une société (1). `Categorie` (idCategorie, libelle) : un jeu relève de 1..* catégories. `Distinction` (idDistinction, nomPrix, annee) : un jeu obtient 0..* distinctions (affichage Nom + Année). Extensions : association réflexive `jeuDeBase` (0..1) / `extensions` (0..*).

**Panier et commandes**
- `Panier` (dateCreation) lié à un Client (1 à 0..1) : ajouterJeu, modifierQuantite, retirerLigne, calculerTotal, vider, getLignes. `LignePanier` (quantite) : getSousTotal.
- `Commande` : numero, dateCommande, statut, adresseLivraison, montantTotal ; changerStatut, calculerMontantTotal, calculerPointsGagnes, appliquerReductionPoints(points):Double, getLignes. `LigneCommande` : quantite, prixUnitaire, titreJeu, qui **figent le prix et le titre au moment de l'achat** (snapshot comptable : un changement de prix ultérieur ne modifie pas la facture).
- `Client.anonymiser()` efface nom, prénom, téléphone, adresse et le solde de fidélité **sans supprimer la ligne**, pour garder l'intégrité des commandes archivées.

**Dons** : `FicheDon` : idDon, titreJeu, etatJeuDon, estComplet, informationsComplementaires, nomImage, dateDepot, statut, contrepartie ; changerStatut, setContrepartie. Un client dépose 0..* fiches, un administrateur en contrôle 0..*.

**Design patterns à implémenter (4 patrons du diagramme)**
1. **Composite** (filtres) : interface `CritereFiltre { accepte(jeu) }` ; feuilles `CritereAge`, `CritereNbJoueurs`, `CritereThematique`, `CritereEtat`, `CritereFormat`, `CriterePrix` ; noeud `CritereEt` (ajouter, retirer, accepte : s'arrête au premier critère qui refuse).
2. **Strategy** (tris) : interface `CritereTri { comparer(j1, j2) }` ; `TriParPrix`, `TriParTitre`, `TriParDateParution` ; `Catalogue.filtrerEtTrier(filtre, tri)`. Chaque tri doit être testable séparément.
3. **Strategy + Factory** (dons) : interface `StrategieRecompense { calculerPoints(fiche, prixValide) }` ; `RecompenseDonComplet` (barème standard), `RecompenseDonIncomplet` (forfait) ; `RecompenseFactory.fabrique(fiche)` (statique, regarde `estComplet`) ; `ServiceDon.traiterDon(fiche, validateur, prixValide)` et `refuserDon(...)`.
4. **Observer** (stock) : `Jeu` est le sujet, `ObservateurStock { mettreAJour(jeu) }`, `AlerteStockCritique` (seuil, modifierSeuil, envoyerNotification(admin, message)).

Citer aussi ceux que Spring fournit (Singleton via les beans, Repository/DAO). L'annexe du dossier liste d'autres patrons du cours possibles (Singleton pour un journal d'audit, Prototype, DAO, Template Method, Interpreter…) : optionnels. Le dossier suggère Composite pour les packs / lots de jeux différents.

## 10. Modèle d'analyse (autre version du dossier)

Une version plus récente du diagramme d'analyse place `Visiteur` (consentementCookies) en haut de la hiérarchie, `consentementRgpd` sur `Client`, `Panier` avec `montantTotal`, `Commande` dérivée de `Panier`, `Ligne` (quantite, prixTotal), `SocieteJeu` identifiée par `siret`, et `complete` sur `Jeu`. Le diagramme de conception détaillée (§9) reste la référence pour le code ; signaler tout écart.

## 11. Évaluations liées au site (utile pour les livrables)

- **R3.01** : application Spring Boot, cahier de recette, déploiement, ergonomie, robustesse.
- **R3.02** : mesures de performance (temps de réponse, mémoire, montée en charge).
- **R3.04** : oral individuel de 15 min sur 2 design patterns tirés au sort, avec les diagrammes de conception : il faut savoir dire ce que chaque pattern apporte au projet et comment il est mis en œuvre. Implémenter les patrons est conseillé.
- **R3.06** : architecture serveurs, déploiement.
- **R3.10** : usage et analyse critique de l'IA générative dans le développement (garder une trace de l'usage de l'IA).
- **R3.12** : présentation en anglais de 15 min (équipe, contexte, specs, outils, démo, Gantt commenté, analyse critique).
- **R3.13** : documentation technique client, ergonomie et design.

## 12. Ce que le PDF ne tranche pas (à valider avec l'équipe)

1. 1 application avec 2 sources de données, ou 2 applications avec API REST.
2. MariaDB (cité dans le dossier) contre autre base.
3. Conversion de « 50 % du prix validé » en points de fidélité.
4. Cartes cadeaux (statut à clarifier).
5. Seuil d'alerte : 5 dans le rapport de conception ; le tableau des besoins parle seulement d'un « certain seuil ».
6. Format « LETTRES » présent dans le rapport mais pas dans les diagrammes.
7. Identifiants : `String` dans les diagrammes, ce qui peut devenir `Long` généré en JPA (à noter si on s'écarte).
