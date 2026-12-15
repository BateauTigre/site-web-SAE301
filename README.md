# La Ludothèque : boutique en ligne de jeux de société (SAE 3.01)

Site web de la SAE 3.01 (BUT Informatique 2e année, IUT de Nantes) : une boutique de jeux de société
neufs et d'occasion, construite à partir du dossier d'analyse de l'équipe (R3.03 / R3.04).

Le site est fait de **deux applications Spring Boot qui communiquent** (exigence du dossier) :

| Application | Port | Rôle | Base |
|---|---|---|---|
| `serveur1-catalogue` | 8081 | jeux, stocks, catégories, alertes de stock ; API JSON | BD 1 (`catalogue`) |
| `serveur2-boutique` | 8080 | le site (pages JSP), comptes, panier, commandes, dons, avis, administration | BD 2 (`boutique`) |

Le nom « La Ludothèque » est provisoire : il est à valider avec l'équipe.

---

## 1. Lancer le projet

Il faut **Java 21** (JDK). Gradle n'a pas besoin d'être installé : le dépôt contient le *wrapper*
(`gradlew` sous Linux/macOS, `gradlew.bat` sous Windows). Le premier lancement télécharge les
dépendances, il faut donc Internet.

**Ordre de démarrage : le serveur 1 d'abord, puis le serveur 2.** Le serveur 2 démarre aussi sans
le serveur 1, mais il affiche alors « Le catalogue ne répond pas » sur les pages qui ont besoin des jeux.

Dans un premier terminal, à la racine du dépôt, lancer le serveur 1 (catalogue). Il crée sa base H2
en mémoire et la remplit avec 63 jeux. Attendre la ligne `Started CatalogueApplication`.

```bash
./gradlew :serveur1-catalogue:bootRun
```

Dans un second terminal, lancer le serveur 2 (le site). Il crée sa base H2 et les comptes de démonstration.

```bash
./gradlew :serveur2-boutique:bootRun
```

Ouvrir ensuite le site dans un navigateur : <http://localhost:8080>.

Sous Windows, remplacer `./gradlew` par `gradlew.bat` dans les commandes (par exemple
`gradlew.bat :serveur1-catalogue:bootRun`).

Lancer tous les tests (JUnit 5 + Mockito) des deux serveurs. Il n'est pas nécessaire que les serveurs tournent.

```bash
./gradlew test
```

Lancer seulement les tests d'un serveur :

```bash
./gradlew :serveur2-boutique:test
```

Arrêter un serveur : `Ctrl + C` dans son terminal. Les bases étant en mémoire, **tout est remis à
zéro à chaque redémarrage** (pratique pour une démonstration).

### Consoles H2 (voir le contenu des bases)

| Base | Adresse | JDBC URL à saisir | Utilisateur / mot de passe |
|---|---|---|---|
| BD 1 | <http://localhost:8081/h2-console> | `jdbc:h2:mem:catalogue` | `sa` / (vide) |
| BD 2 | <http://localhost:8080/h2-console> | `jdbc:h2:mem:boutique` | `sa` / (vide) |

### Passer à MariaDB

Le dossier cite MariaDB. Dans chaque `src/main/resources/application.properties`, les lignes MariaDB
sont déjà écrites en commentaire : créer les deux bases (`sae301_catalogue` et `boutique`), commenter
les trois lignes H2, décommenter les lignes MariaDB et mettre le bon utilisateur et mot de passe.
Rien d'autre ne change dans le code (Spring Data JPA s'adapte au SGBD).

### Comptes de démonstration

Ce sont des données fictives créées par les `DataSeeder` au démarrage.

| Rôle | Identifiant (e-mail) | Mot de passe | Ce qu'il y a dedans |
|---|---|---|---|
| Administrateur | `admin@ludotheque-sae301.fr` | `Admin2026!` | espace `/admin` |
| Client | `camille.martin@exemple.fr` | `Client2026!` | 2 commandes, 2 600 points, 2 dons (dont un validé), 1 avis |
| Client | `lucas.bernard@exemple.fr` | `Client2026!` | 2 commandes, 5 200 points, 1 don en contrôle, 2 avis |

Pour voir une alerte de stock : commander un exemplaire de « Dr Maboule » (3 en stock) avec un
compte client, puis ouvrir `/admin` avec le compte administrateur.

---

## 2. Architecture et dossiers

```
site-web-sae301/
├── build.gradle, settings.gradle      projet Gradle multi-projets (3 sous-projets)
├── commun/                             objets échangés en JSON entre les 2 serveurs (le contrat de l'API)
├── serveur1-catalogue/                 application Spring Boot n°1 (port 8081)
│   └── src/main/java/iut/nantes/sae301/catalogue/
│       ├── config/        DataSeeder (63 jeux), clé d'API, configuration web
│       ├── controller/    CatalogueApiController (API JSON) et gestion des erreurs de l'API
│       ├── entity/        Jeu, SocieteJeu, Categorie, Distinction, Notification, EtatJeu, FormatJeu
│       ├── exception/     erreurs métier (jeu introuvable, stock insuffisant, critère invalide)
│       ├── filtre/        PATTERN Composite : CritereFiltre, CritereEt, CritereAge, ...
│       ├── tri/           PATTERN Strategy : CritereTri, TriParPrix, TriParTitre, TriParDateParution
│       ├── observateur/   PATTERN Observer : ObservateurStock, AlerteStockCritique
│       ├── repository/    interfaces JpaRepository
│       └── service/       Catalogue, CatalogueService, StockService (réservation atomique), AlerteService
├── serveur2-boutique/                  application Spring Boot n°2 (port 8080)
│   ├── src/main/java/iut/nantes/sae301/boutique/
│   │   ├── catalogue/     CatalogueClient : le SEUL endroit qui appelle le serveur 1
│   │   ├── config/        DataSeeder, contrôle d'accès + CSRF, BCrypt, pages d'erreur
│   │   ├── controller/    un contrôleur par fonctionnalité (panier, compte, commande, dons, admin...)
│   │   ├── entity/        Utilisateur, Client, Administrateur, Commande, LigneCommande, FicheDon, Avis, enums
│   │   ├── formulaire/    objets de formulaire + validation (messages par champ)
│   │   ├── panier/        Panier et LignePanier (gardés en session HTTP)
│   │   ├── recompense/    PATTERN Strategy + Factory : récompense des dons
│   │   ├── regles/        ReglesFidelite (toutes les constantes de points au même endroit)
│   │   ├── repository/    interfaces JpaRepository
│   │   ├── service/       CommandeService, CompteService, ServiceDon, AvisService, tableau de bord...
│   │   └── session/       SessionUtilisateur : ce qui est rangé dans la HttpSession
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── static/        css/style.css, js/curseur.js, js/site.js, polices/, images/ (illustrations des jeux)
│   └── src/main/webapp/WEB-INF/jsp/    pages JSP (+ fragments/ inclus, admin/)
├── docs/performance.md                 comment mesurer les temps de réponse et la montée en charge
└── CREDITS.md                          licences des polices et origine des images
```

### Répartition possible pour une équipe de 4 à 5

Les paquets sont découpés par fonctionnalité pour que chacun travaille dans « ses » fichiers :

1. **Catalogue et stock** : tout `serveur1-catalogue` (filtres, tris, observateur, API).
2. **Comptes, RGPD et sécurité** : `CompteController`, `CompteService`, `Utilisateur/Client/Administrateur`, `config/`, pages `connexion`, `inscription`, `compte`, `confidentialite`.
3. **Panier, commandes, paiement, fidélité** : `panier/`, `CommandeController`, `CommandeService`, `regles/`, pages `panier`, `commande-validation`, `paiement`, `facture`.
4. **Dons et avis** : `DonController`, `ServiceDon`, `recompense/`, `StockagePhotosService`, `AvisController`, pages `dons*`.
5. **Administration et design** : contrôleurs `Admin*`, `TableauDeBordController`, pages `admin/`, `style.css`.

### Pourquoi deux applications (et pas une avec deux bases)

Le dossier laissait la question ouverte. Deux applications qui communiquent par une API JSON collent
au schéma du dossier (« 2 serveurs communicants, chacun avec sa base ») : chaque serveur a sa propre
base, aucune clé étrangère ne traverse les deux bases, et le stock n'est modifié que par le serveur 1.

### Ce qui traverse les deux serveurs

- Une `LigneCommande` (BD 2) garde **l'identifiant du jeu** (`idJeu`, sans clé étrangère) **et une
  copie du titre et du prix** au moment de l'achat : la facture ne change pas si le prix change ensuite.
- Le serveur 2 appelle le serveur 1 par `CatalogueClient` (RestClient) avec un en-tête `X-Cle-Api`
  (clé partagée, dans les deux `application.properties`) ; sans clé, le serveur 1 répond 401.
- Délais d'attente : 2 s pour se connecter, 5 s pour lire. Si le serveur 1 ne répond pas,
  `CatalogueIndisponibleException` est levée et la page affiche un message clair (jamais une page 500).

### API du serveur 1 (lue seulement par le serveur 2)

| Méthode et chemin | Rôle |
|---|---|
| `GET /api/jeux?age=&joueursMin=&joueursMax=&theme=&format=&etat=&prixMin=&prixMax=&tri=` | recherche filtrée et triée |
| `GET /api/jeux/{id}` | fiche d'un jeu (avec extensions et distinctions) |
| `GET /api/referentiel` | listes des catégories, formats, sociétés (pour les formulaires) |
| `POST /api/jeux`, `PUT /api/jeux/{id}`, `DELETE /api/jeux/{id}` | gestion du catalogue (admin) |
| `POST /api/jeux/{id}/reapprovisionnement`, `POST /api/jeux/{id}/prix` | stock et prix (admin) |
| `POST /api/stock/reservations` | **réservation atomique** de toutes les lignes d'une commande |
| `POST /api/stock/liberations` | remise en stock (commande annulée) |
| `GET /api/alertes`, `POST /api/alertes/seuil`, `POST /api/alertes/{id}/lue` | alertes de stock |

### Chemin d'une requête : du clic à la page

Exemple 1, « Ajouter au panier » sur la fiche d'un jeu :

1. Le navigateur envoie `POST /panier/ajouter` (formulaire de `fiche-jeu.jsp`, avec le jeton `_csrf`).
2. `ControleAccesInterceptor.preHandle` vérifie le jeton CSRF de la session.
3. `PanierController.ajouter` demande le jeu à `CatalogueClient.jeu(id)`.
4. `CatalogueClient` envoie `GET http://localhost:8081/api/jeux/{id}` (en-tête `X-Cle-Api`).
5. Côté serveur 1 : `CleApiInterceptor` vérifie la clé, `CatalogueApiController` appelle `CatalogueService`,
   qui lit le jeu par `JeuRepository` et renvoie un `JeuDto` converti en JSON.
6. De retour au serveur 2 : le titre et le prix viennent du serveur 1 (jamais du formulaire) ;
   `Panier.ajouterJeu` met à jour le panier rangé dans la `HttpSession` ; la quantité totale de ce jeu
   ne peut jamais dépasser son stock dans le magasin.
7. Le contrôleur renvoie `redirect:/jeux/{id}` (la page d'où vient le clic, comme `redirect:/` du cours)
   avec un message « flash » (« … a été ajouté à votre panier »).
8. Le navigateur suit la redirection : `GET /jeux/{id}` → `CatalogueController.ficheJeu` → `fiche-jeu.jsp`.
   Le message s'affiche dans une bulle fixée en bas à droite de l'écran, et `js/site.js` remet la page
   à la position où était l'utilisateur avant le clic.

Exemple 2, « Valider ma commande » :

1. `POST /commande/validation` → l'intercepteur vérifie CSRF **et** que l'utilisateur est un client
   connecté (sinon : page de connexion, puis retour ici ; le panier est conservé).
2. `CommandeService.validerPanier` vérifie le palier de points, puis appelle **une seule fois**
   `CatalogueClient.reserver` → `POST /api/stock/reservations` avec toutes les lignes.
3. Serveur 1 : `StockService.reserver` ouvre une transaction, verrouille chaque jeu
   (`SELECT ... FOR UPDATE` via `findByIdPourMiseAJour`), vérifie **tout** le stock puis seulement
   décrémente (`Jeu.reserver`, qui prévient l'observateur d'alerte). Sinon rien n'est réservé (ROLLBACK).
4. Serveur 2 : la `Commande` (statut `EN_COURS`) est enregistrée avec le titre et le prix renvoyés
   par le serveur 1 → `redirect:/commande/{numero}/paiement` → `paiement.jsp`.
5. Si le stock manque : le panier est ajusté et la page du panier explique quel jeu a été modifié.

---

## 3. Du diagramme de conception au code (classe par classe)

Référence : diagramme de conception détaillée du dossier (§9 du résumé). Les écarts sont en fin de document.

### Énumérations

| Diagramme | Code |
|---|---|
| `EtatJeu` (NEUF, OCCASION) | `serveur1-catalogue/.../entity/EtatJeu.java` |
| `FormatJeu` (PLATEAU, CARTES, DES, TUILES, FIGURINES, PIONS_JETONS, BOIS + LETTRES) | `serveur1-catalogue/.../entity/FormatJeu.java` (LETTRES ajouté, cité par le rapport) |
| `EtatDon` (EXCELLENT, BON, MAUVAIS) | `serveur2-boutique/.../entity/EtatDon.java` |
| `StatutCommande` (EN_COURS, PAYEE, EXPEDIEE, ANNULEE) | `serveur2-boutique/.../entity/StatutCommande.java` |
| `StatutDon` (DEPOSE, EN_CONTROLE, VALIDE, REFUSE) | `serveur2-boutique/.../entity/StatutDon.java` |

### Serveur 1 : catalogue et stock

| Diagramme | Code | Remarques |
|---|---|---|
| `Jeu` | `entity/Jeu.java` | tous les attributs ; `reserver(quantite)` (vérifie, décrémente, `notifier()`), `reapprovisionner`, `modifierPrix`, `estEnRupture`, `ajouterObservateur`, `retirerObservateur`, `notifier`. Association réflexive `jeuDeBase` / `extensions`. Ajout : `dureePartie`. |
| `SocieteJeu` | `entity/SocieteJeu.java` | `idSociete`, `nom` (pas de `siret`, voir écarts) |
| `Categorie` | `entity/Categorie.java` | `idCategorie`, `libelle` ; un jeu a 1..* catégories (`@ManyToMany`) |
| `Distinction` | `entity/Distinction.java` | `idDistinction`, `nomPrix`, `annee` |
| `ObservateurStock` | `observateur/ObservateurStock.java` | interface `mettreAJour(jeu)` |
| `AlerteStockCritique` | `observateur/AlerteStockCritique.java` | `SEUIL_ALERTE = 5`, `modifierSeuil`, `envoyerNotification(admin, message)` |
| (notification aux admins) | `entity/Notification.java` | alerte enregistrée en base 1 + e-mail **simulé** (écrit dans le journal) |
| `CritereFiltre` et ses feuilles, `CritereEt` | `filtre/*.java` | Composite, voir §4 |
| `CritereTri`, `TriParPrix`, `TriParTitre`, `TriParDateParution` | `tri/*.java` | Strategy, voir §4 |
| `Catalogue.filtrerEtTrier(filtre, tri)` | `service/Catalogue.java` | |
| (réservation atomique S2 → S1) | `service/StockService.java` | `reserver`, `liberer` |

### Serveur 2 : utilisateurs, panier, commandes, dons

| Diagramme | Code | Remarques |
|---|---|---|
| `Utilisateur` (abstraite) | `entity/Utilisateur.java` | `id`, `login`, `password` (empreinte BCrypt, sans accesseur de lecture public), `dateInscription`, `consentementRgpd` (+ `dateConsentement`) ; `seConnecter`. `seDeconnecter` est fait par `SessionUtilisateur.deconnecter` (c'est la session qu'on détruit). |
| `Client` | `entity/Client.java` | `nom`, `prenom`, `telephone`, `adresseLivraison`, `pointsFidelite` ; `validerPanier`, `consulterHistorique`, `deposerFicheDon`, `ajouterPoints`, `utiliserPoints` (refuse un solde négatif), `anonymiser` |
| `Administrateur` | `entity/Administrateur.java` | ses actions (`reapprovisionner`, `modifierPrix`, `modifierSeuilAlerte`) sont dans `service/AdministrationService.java`, `validerDon` / `refuserDon` dans `service/ServiceDon.java` : le dossier demande d'éviter le « God Object » |
| `Panier`, `LignePanier` | `panier/Panier.java`, `panier/LignePanier.java` | `ajouterJeu`, `modifierQuantite`, `retirerLigne`, `calculerTotal`, `vider`, `getLignes`, `getSousTotal` ; ajout : `mettreAJourStock` (la ligne garde le stock du jeu pour ne jamais le dépasser). Rangé dans la `HttpSession` (pas en base) pour servir aussi au visiteur. |
| `Commande` | `entity/Commande.java` | `numero`, `dateCommande`, `statut`, `adresseLivraison`, `montantTotal` ; `changerStatut` (cycle de vie contrôlé), `calculerMontantTotal`, `calculerPointsGagnes`, `appliquerReductionPoints`, `getLignes` |
| `LigneCommande` | `entity/LigneCommande.java` | `quantite`, `prixUnitaire`, `titreJeu` figés à l'achat + `idJeu` (référence au serveur 1, sans clé étrangère) |
| `FicheDon` | `entity/FicheDon.java` | `idDon`, `titreJeu`, `etatJeuDon`, `estComplet`, `informationsComplementaires`, `nomImage`, `dateDepot`, `statut`, `contrepartie` ; `changerStatut`, `setContrepartie`. Ajouts du circuit de don : `editeur`, `prixAchat`, `piecesManquantes`, `prixValide`, `etiquetteSuivi`, plusieurs photos. |
| `StrategieRecompense`, `RecompenseDonComplet`, `RecompenseDonIncomplet`, `RecompenseFactory.fabrique(fiche)` | `recompense/*.java` | Strategy + Factory, voir §4 |
| `ServiceDon.traiterDon(fiche, validateur, prixValide)`, `refuserDon(...)` | `service/ServiceDon.java` | |
| (avis /5 du besoin Am) | `entity/Avis.java`, `service/AvisService.java` | absent du diagramme, ajouté pour le besoin |

---

## 4. Design patterns

Chaque classe concernée commence par un commentaire `PATTERN : nom, rôle, pourquoi ici`.

| Pattern | Où | À quoi il sert ici |
|---|---|---|
| **Composite** | `serveur1-catalogue/.../filtre/` : `CritereFiltre` (composant), `CritereAge`, `CritereNbJoueurs`, `CritereThematique`, `CritereEtat`, `CritereFormat`, `CriterePrix` (feuilles), `CritereEt` (nœud) ; construit par `CriteresRecherche` | les filtres cochés par le visiteur s'assemblent en un seul critère ; `CritereEt.accepte` s'arrête au premier refus ; on ajoute un filtre sans toucher aux autres |
| **Strategy** (tris) | `serveur1-catalogue/.../tri/` : `CritereTri`, `TriParPrix`, `TriParTitre`, `TriParDateParution` ; utilisé par `Catalogue.filtrerEtTrier` | le tri choisi est un objet interchangeable, testable seul (`CritereTriTest`) |
| **Observer** | `serveur1-catalogue/.../observateur/` : `Jeu` (sujet), `ObservateurStock`, `AlerteStockCritique` | quand une réservation fait passer le stock sous le seuil, l'alerte est créée sans que `Jeu` connaisse les administrateurs |
| **Strategy + Factory** (dons) | `serveur2-boutique/.../recompense/` : `StrategieRecompense`, `RecompenseDonComplet`, `RecompenseDonIncomplet`, `RecompenseFactory.fabrique(fiche)` ; utilisé par `ServiceDon.traiterDon` | la fabrique choisit le barème selon `estComplet` ; le service ne contient aucun `if` sur le type de don |

**Patterns fournis par Spring (cités, pas réécrits)** :

- **Singleton** : chaque `@Service`, `@Controller`, `@Repository` est un bean créé une seule fois par Spring et partagé (ex. `CatalogueClient`, `AlerteStockCritique`).
- **Repository / DAO** : les interfaces `JpaRepository` (`JeuRepository`, `CommandeRepository`...) ; Spring écrit l'implémentation.
- **Injection de dépendances / Inversion de contrôle** : `@Autowired`.
- **Front Controller** : le `DispatcherServlet` de Spring MVC reçoit toutes les requêtes et choisit le contrôleur.
- **MVC** : contrôleurs Spring, modèle (`Model`), vues JSP.
- **Template Method** : `RestClient` / `JpaRepository` gèrent tout le déroulé et nous laissent seulement les parties variables.
- **Intercepteur (Chain of Responsibility)** : `ControleAccesInterceptor` et `CleApiInterceptor` passent avant chaque contrôleur.

**Composite pour les lots de jeux : pas fait.** Le dossier le suggère pour des « packs » de jeux,
mais aucun besoin (FE à Am) ne décrit de lot à vendre (prix d'un lot, stock d'un lot, réservation
d'un lot). Le faire aurait obligé à inventer ces règles. Le Composite est déjà présent pour les filtres.
Si l'équipe veut des lots : une interface `ElementCatalogue` avec `Jeu` (feuille) et `LotDeJeux`
(nœud, prix = somme moins remise, réservation = réserver chaque jeu du lot dans la même transaction).

---

## 5. Règles métier

### Stock

- Neuf / Occasion est une propriété du stock : un même jeu peut exister deux fois (une ligne par état).
- Affichage au client : **« En stock »** (chiffre masqué), **« Plus que X exemplaires »** si le stock
  est inférieur à 5, **« Rupture de stock »** à 0 (fragment `fragments/stock.jspf`).
- Réservation atomique (`StockService.reserver`) : une transaction, verrou `FOR UPDATE` sur chaque jeu,
  vérification de **toutes** les lignes avant de décrémenter ; si une seule ligne manque, rien n'est
  réservé (ROLLBACK) et le serveur 1 répond 409 avec le stock disponible. Le serveur 2 ajuste alors le
  panier et explique au client ce qui a changé.
- Le stock est réservé à la validation de la commande (statut `EN_COURS`), avant le paiement simulé.
  Une commande annulée (par le client ou l'administrateur) rend son stock au serveur 1.
- Alerte : quand le stock d'un jeu passe **sous le seuil** (5 par défaut, `SEUIL_ALERTE`), une
  `Notification` est enregistrée et un e-mail **simulé** est écrit dans le journal du serveur 1.
  L'administrateur voit les alertes sur `/admin` et peut changer le seuil.

### Fidélité (`regles/ReglesFidelite.java`)

- **10 points par euro payé, montant arrondi à l'euro supérieur** (décision des fondateurs de la boutique) :
  25,98 € → 26 € → **260 points** ; 5,01 € → 6 € → **60 points** ; 25,00 € tout rond → 250 points
  (`ReglesFidelite.pointsPour`, calcul en centimes pour éviter les erreurs d'arrondi).
  Crédités au **paiement** (commande `PAYEE`), calculés sur le montant réellement payé (après réduction).
- Paliers : **2 000 points = 10 €**, **5 000 points = 40 €** de réduction sur la commande, choisis
  à la validation ; les points sont retirés au paiement. Pas de péremption, pas de transfert entre clients.
- Une réduction ne peut pas dépasser le montant de la commande.

### Dons (`ServiceDon`, `recompense/`)

1. Le client dépose une fiche (titre, éditeur, état estimé, prix d'achat, complet ou non, pièces
   manquantes, description, 1 à 3 photos). Statut **DEPOSE** ; une **étiquette de suivi** est générée
   (`DON-AAAAMMJJ-XXXXXX`) à imprimer et coller sur le colis.
2. L'administrateur réceptionne le colis : **EN_CONTROLE**.
3. Il conclut :
   - jeu complet et conforme : **VALIDE**, points = **50 % du prix validé × 10 points par euro**
     (ex. 30 € validés → 15 € → 150 points) ;
   - jeu incomplet mais valorisable : **VALIDE**, forfait de **50 points** ;
   - refus : **REFUSE**, aucune contrepartie.

### Avis

Note de 1 à 5 avec commentaire, **seulement pour un jeu acheté** (commande `PAYEE` ou `EXPEDIEE`),
un avis par client et par jeu.

---

## 6. Sécurité et RGPD

| Point | Mise en œuvre |
|---|---|
| Mots de passe | hachés avec **BCrypt** (`SecuriteConfig`) ; jamais affichés, jamais écrits dans le journal, jamais renvoyés dans un formulaire. 8 caractères minimum avec lettre et chiffre. |
| Session | connexion par `HttpSession` (`SessionUtilisateur`) ; `changeSessionId()` à la connexion (contre la fixation de session) ; cookie de session `HttpOnly`, `SameSite=Lax`, jamais dans l'URL ; expiration 30 min. |
| Rôles | `ControleAccesInterceptor` : pages client (`/compte`, `/commande`, `/dons`, `/avis`) réservées aux clients, `/admin` réservé au rôle ADMIN. Un client ne voit jamais la commande, le don ou les photos d'un autre (réponse « introuvable »). |
| CSRF | jeton aléatoire en session, champ caché `_csrf` dans **chaque** formulaire POST, vérifié avant chaque POST. |
| Actions qui modifient | toujours en **POST** (formulaire + redirection). Le cours utilise `GET /delete/{id}` pour aller vite ; ici c'est évité car un simple lien (ou une image piégée sur un autre site, ou un préchargement du navigateur) suffirait à supprimer un jeu. La suppression demande en plus une case de confirmation. |
| Injections SQL | seulement des requêtes dérivées (`findByLogin`...) ou du JPQL avec paramètres (`:id`) ; aucune concaténation. |
| XSS | tout texte saisi par un utilisateur est affiché avec `<c:out>` (ou `fn:escapeXml`). Testé avec un avis contenant `<script>`. |
| Redirections | le paramètre `retour` de la connexion n'accepte qu'un chemin interne (pas `//site-pirate`). |
| Envoi de photos | 5 Mo max par photo, 3 photos max, **jpg / png / webp** seulement, vérifiés par le **contenu** du fichier (signature) et pas seulement par l'extension ; renommées avec un **UUID** ; stockées hors du site public (`serveur2-boutique/uploads/`, ignoré par Git) et servies seulement au propriétaire du don et à l'administrateur. |
| API du serveur 1 | protégée par la clé `X-Cle-Api`. |
| **RGPD : consentement** | case obligatoire à l'inscription, date du consentement enregistrée et affichée dans « Mon compte ». |
| **RGPD : cookies** | bandeau Accepter / Refuser. Le cookie « se souvenir de mon identifiant » (`dernierLogin`, l'e-mail seulement, jamais le mot de passe) n'est créé que si les cookies ont été acceptés **et** la case cochée. |
| **RGPD : droit à l'oubli** | « Supprimer mon compte » (avec mot de passe) appelle `Client.anonymiser()` : nom, prénom, téléphone, adresses (aussi celles des commandes), e-mail et points effacés, mot de passe rendu inutilisable ; la ligne et les commandes restent (obligation de garder les factures), sans donnée personnelle. |
| **RGPD : pages** | « Confidentialité » (`/confidentialite`) et « Mentions légales » (`/mentions-legales`), liées dans le pied de page. |

---

## 7. Robustesse : pas d'erreur 400, 404 ou 500 en usage normal

- Chaque formulaire est vérifié **dans le navigateur** (`required`, `min`, `max`, `type="email"`...)
  **et sur le serveur** (classes de `formulaire/`) ; en cas d'erreur la page est réaffichée avec les
  valeurs saisies et un message sous chaque champ fautif (le mot de passe n'est jamais réaffiché).
- Filtres incohérents (âge négatif, min > max, prix texte...) : message clair et catalogue complet.
- Identifiant inconnu ou mal écrit (`/jeux/999`, `/jeux/abc`, numéro de commande d'un autre client) :
  redirection vers une page sûre avec un message.
- Serveur 1 arrêté : l'accueil s'affiche avec un message ; le catalogue et les fiches affichent la
  page « Le catalogue ne répond pas » (code 503) ; le panier reste consultable.
- Photo trop lourde, mauvais format : message dans le formulaire de don.
- POST sans jeton CSRF (page restée ouverte trop longtemps) : retour à l'accueil avec « La page a expiré ».
- Adresse qui n'existe pas : page d'erreur aux couleurs du site (`error.jsp`), jamais la page blanche de Tomcat.
- Stock épuisé entre l'ajout au panier et la commande : panier ajusté et message.

---

## 8. Interface

- Pages JSP + HTML/CSS seuls, **aucun framework, aucun npm**. Une seule feuille : `static/css/style.css`
  (couleurs et tailles en variables CSS au début du fichier).
- Quatre couleurs : beige `#EFE6D2`, sable `#CDBF95`, vert sauge `#6E8B5A` (décor seulement),
  vert forêt `#1F3D2B`. Fond en dégradé beige → sable, en-tête et pied vert foncé, texte vert foncé sur beige.
- Polices hébergées dans le projet (pas d'appel à Google Fonts au chargement) : Bitter (titres) et
  Atkinson Hyperlegible (texte, conçue pour la lisibilité).
- Accessibilité : contrastes vérifiés (texte ≥ 4,5:1), focus visible, labels sur tous les champs, cibles
  de 44 px minimum, lien « Aller au contenu », site utilisable au clavier, mises en page pour mobile.
- Les erreurs n'utilisent pas de rouge (hors palette) : fond sable, bordure épaisse et icône.
- JavaScript (deux petits fichiers, le site fonctionne sans eux) :
  - `js/curseur.js` : doubles curseurs **prix** et **nombre de joueurs** du catalogue ; sans JavaScript,
    les champs numériques font le même travail ;
  - `js/site.js` : garde la position dans la page après un formulaire (ajout au panier, quantité,
    filtres…) au lieu de remonter en haut, et gère les bulles de message (bouton Fermer, disparition
    des confirmations après 6 s ; les erreurs restent jusqu'à ce qu'on les ferme).
- Messages après une action : **bulle flottante** fixée en bas à droite (pleine largeur sur mobile),
  qui ne bouge pas quand on fait défiler la page.
- Filtres du catalogue dans cet ordre : prix, nombre de joueurs, état, thème, type, âge. Les champs prix
  et joueurs sont pré-remplis avec les bornes du **catalogue entier** (prix le plus bas / le plus haut
  arrondis à l'euro, joueurs minimum / maximum), envoyées par le serveur 1 dans la même réponse
  que les jeux. Des bornes laissées telles quelles ne comptent pas comme un filtre.
- Panier : quantité de chaque jeu limitée à son **stock dans le magasin** (un jeu d'occasion en un seul
  exemplaire ne peut pas passer à 2) ; le stock est redemandé au serveur 1 à chaque changement de quantité.
  « Vider le panier » demande une confirmation (élément `<details>`, sans JavaScript).
- Fragments communs inclus dans chaque page : `fragments/entete.jspf`, `pied.jspf`, `carte-jeu.jspf`, `stock.jspf`...

### Images des jeux : à remplacer

Les jaquettes des jeux du commerce sont protégées par le droit d'auteur et nous n'avons trouvé aucune
image sous licence libre utilisable pour ces boîtes. Chaque jeu a donc une **illustration provisoire
en SVG** faite pour le projet (motif selon le format du jeu + titre), dans
`serveur2-boutique/src/main/resources/static/images/jeux/`. Aucune image n'est chargée depuis un autre site.

Pour mettre une vraie image : obtenir l'accord de l'éditeur (ou utiliser une image sous licence libre,
à citer dans `CREDITS.md`), déposer le fichier (`.jpg` ou `.webp`) dans ce dossier, puis changer le nom
de fichier du jeu dans `serveur1-catalogue/.../config/DataSeeder.java` (ou par l'admin, « Modifier le jeu »).

Images à fournir (titre du jeu et fichier provisoire actuel) :

Monopoly (`monopoly.svg`), Uno (`uno.svg`), Jeu de 52 cartes (`jeu-de-52-cartes.svg`), Coffret Échecs, Dames et Backgammon (`echecs-dames-backgammon.svg`), 1000 Bornes (`1000-bornes.svg`), Yams (`yams.svg`), Scrabble (`scrabble.svg`), Cluedo (`cluedo.svg`), Skyjo (`skyjo.svg`), Dr Maboule (`dr-maboule.svg`), Dobble (`dobble.svg`), Les Loups-garous de Thiercelieux (`loups-garous.svg`), Puissance 4 (`puissance-4.svg`), Bataille navale (`bataille-navale.svg`), Mastermind (`mastermind.svg`), 7 Wonders Duel (`7-wonders-duel.svg`), Dice Throne (`dice-throne.svg`), Trio (`trio.svg`), Carcassonne (`carcassonne.svg`), Carcassonne – Auberges et Cathédrales (`carcassonne-auberges.svg`), Ark Nova (`ark-nova.svg`), Dixit (`dixit.svg`), When I Dream (`when-i-dream.svg`), Crack List (`crack-list.svg`), Time Bomb (`time-bomb.svg`), Bang! (`bang.svg`), Tic Tac Boum (`tic-tac-boum.svg`), Croque Carotte (`croque-carotte.svg`), SOS Ouistiti (`sos-ouistiti.svg`), Triominos (`triominos.svg`), Rummikub (`rummikub.svg`), Taxi Folie (`taxi-folie.svg`), Devine Tête (`devine-tete.svg`), Top Ten (`top-ten.svg`), Flip 7 (`flip-7.svg`), Jungle Speed (`jungle-speed.svg`), Contrario (`contrario.svg`), Galèrapagos (`galerapagos.svg`), Esquissé ? (`esquisse.svg`), Miro Bolo (`miro-bolo.svg`), Time's Up! Party (`times-up.svg`), Cryptid (`cryptid.svg`), Wingspan (`wingspan.svg`), Qwirkle (`qwirkle.svg`), Blokus (`blokus.svg`), Quoridor (`quoridor.svg`), Azul (`azul.svg`), Catan (`catan.svg`), Catan – Marins (`catan-marins.svg`), Les Aventuriers du Rail (`aventuriers-du-rail.svg`), Colt Express (`colt-express.svg`), Abalone (`abalone.svg`), Othello (`othello.svg`), Unlock! Escape Adventures (`unlock.svg`), Unlock! Mythic Adventures (`unlock-mythic.svg`), Terraforming Mars (`terraforming-mars.svg`), Warhammer 40,000 – Kit d'initiation (`warhammer.svg`), Donjons & Dragons – Kit d'initiation (`donjons-et-dragons.svg`).

Les 5 exemplaires d'occasion du catalogue de départ reprennent l'image du jeu neuf. Un jeu ajouté
par l'administrateur sans nom d'image affiche `a-venir.svg`.

---

## 9. Tests

`./gradlew test` lance **112 tests** (55 pour le serveur 1, 57 pour le serveur 2) ; tous passent.
JUnit 5, Mockito (`@MockitoBean` pour remplacer le serveur 1 dans les tests du serveur 2), MockMvc pour les contrôleurs.

### Serveur 1

- `JeuTest` : réserver décrémente ; tout le stock → rupture ; plus que le stock → rien ne change ; quantité nulle ou négative refusée ; prix et stock négatifs refusés ; observateurs prévenus ; réservation refusée sans notification ; extensions.
- `CritereFiltreTest` (Composite) : chaque feuille (âge, joueurs avec intervalles qui se chevauchent, thème sans casse, état, format, prix bornes incluses) ; `CritereEt` vide, imbriqué, arrêt au premier refus, retrait d'un critère.
- `CriteresRechercheTest` : construction du filtre à partir des paramètres, valeurs invalides refusées, choix du tri.
- `CritereTriTest` (Strategy) : prix croissant/décroissant, titre avec accents, date du plus récent au plus ancien.
- `CatalogueTest` : `filtrerEtTrier` sans rien puis avec filtre et tri.
- `AlerteStockCritiqueTest` (Observer) : seuil 5, notification sous le seuil, rupture, seuil modifiable.
- `StockServiceTest` : réservation réussie, stock insuffisant sans rien réserver, lignes du même jeu additionnées, libération, alerte ; **deux réservations simultanées du dernier stock : une seule réussit** ; **30 réservations parallèles** (voir `docs/performance.md`).
- `JeuRepositoryTest` : enregistrement avec associations, requêtes dérivées, verrou.
- `CatalogueApiControllerTest` : clé d'API obligatoire, recherche, 400 avec message pour un critère invalide, 404 jeu inconnu, 409 stock insuffisant, JSON illisible, création invalide, seuil.

### Serveur 2

- `PanierTest`, `CommandeTest`, `ClientTest` : quantités jamais au-dessus du stock (occasion à 1 exemplaire), stock qui baisse → panier réduit, points arrondis à l'euro supérieur (25,98 € → 260, 5,01 € → 60, 25,00 € → 250), totaux au centime, cycle de vie du statut, copie titre/prix, points (ajout, retrait, solde négatif refusé), BCrypt, anonymisation.
- `RecompenseTest`, `ReglesFidelite` via `CommandeTest` : 50 % × 10 pour un don complet, forfait 50 points, choix de la stratégie par la fabrique ; 10 points/€, paliers 2 000 et 5 000.
- `FormulairesTest` : bornes des curseurs non comptées comme filtres, chaque champ d'inscription en erreur a son message, recherche incohérente, pièces manquantes exigées.
- `StockagePhotosServiceTest` : photo valide renommée en UUID, faux fichier image refusé, trop de photos ou trop lourde, noms dangereux (`../`) ignorés.
- `RepositoriesTest` : héritage Client/Administrateur dans une table, « a acheté ce jeu », ventes par jeu, note moyenne.
- `CommandeServiceTest` (serveur 1 simulé) : commande créée avec le prix du serveur 1, stock insuffisant → panier ajusté, palier sans assez de points refusé avant tout appel, paiement (points), annulation rend le stock, commande d'un autre client invisible.
- `ServiceDonTest` : dépôt avec étiquette, validation complète, forfait, refus, prix validé obligatoire.
- `CatalogueClientTest` : serveur 1 arrêté → exception claire.
- `ControleursTest` (MockMvc) : accueil et catalogue, filtre incohérent sans erreur, lien invalide redirigé, serveur 1 arrêté → page claire, ajout au panier en session, POST sans CSRF refusé, pages client et admin protégées, connexion, inscription invalide réaffichée, suppression par GET impossible, quantité du panier limitée au stock, bornes des curseurs.

### Parcours vérifiés à la main dans un navigateur (les deux serveurs lancés)

Bandeau cookies ; filtres (dont « Occasion ») et message pour un filtre incohérent ; panier visiteur ;
commande sans compte → connexion → inscription avec erreurs (valeurs gardées) → retour à la validation ;
réservation et paiement simulé avec points gagnés ; « Plus que 1 exemplaire » ; deux clients sur le
dernier exemplaire → le second voit « stock insuffisant » et son panier ajusté ; avis publié (et code
HTML neutralisé) ; faux fichier image refusé ; don avec photo et étiquette ; photo inaccessible à un autre
client ; client bloqué sur `/admin` ; alertes de stock (Dr Maboule) ; validation d'un don (150 points) ;
réapprovisionnement ; prix invalide refusé avec message ; export CSV ; droit à l'oubli puis connexion
impossible ; serveur 1 arrêté → messages clairs. Aucune réponse HTTP ≥ 400 pendant le parcours.

---

## 10. Versions

| Outil | Version |
|---|---|
| Java | 21 |
| Gradle (wrapper) | 9.9.1 |
| Spring Boot | 4.1.2 (comme le projet du cours) ; Spring Framework 7.0 |
| Plugin `io.spring.dependency-management` | 1.1.7 |
| Tomcat (intégré) + Jasper (JSP) | 11.0 |
| Hibernate (JPA) | 7.4 |
| H2 | 2.4 |
| Pilote MariaDB | version gérée par Spring Boot |
| JSTL | API 3.0.2, implémentation Glassfish 3.0.1 (URI `jakarta.tags.core`, `fmt`, `functions`) |
| spring-security-crypto (BCrypt) | 7.1 |
| JUnit / Mockito | 5 (Jupiter) / version gérée par Spring Boot |

---

## 11. Hors cours

Ce qui dépasse le cours R3.01, utilisé seulement quand c'était nécessaire. Dans le code, chaque endroit
porte un commentaire `HORS COURS : pourquoi, et comment ça marche`.

| Élément | Où | Pourquoi |
|---|---|---|
| `@RestController` (API JSON) | `CatalogueApiController` | le serveur 1 répond en JSON au serveur 2, pas avec des JSP |
| `RestClient` | `CatalogueClient` | appeler le serveur 1 depuis le serveur 2 |
| `HandlerInterceptor` | `ControleAccesInterceptor`, `CleApiInterceptor` | vérifier connexion, rôle, CSRF et clé d'API une seule fois pour toutes les pages (au lieu du `if (session...)` du cours recopié partout) |
| `@ControllerAdvice` / `@ExceptionHandler` | `GestionErreurs`, `GestionErreursApi` | transformer les erreurs (serveur 1 arrêté, fichier trop gros...) en pages ou messages clairs |
| `@Transactional` et `@Lock(PESSIMISTIC_WRITE)` | `StockService`, `JeuRepository`, services du serveur 2 | le dossier exige `FOR UPDATE` / `COMMIT` / `ROLLBACK` pour ne jamais survendre |
| BCrypt (`spring-security-crypto`, sans Spring Security complet) | `SecuriteConfig` | mots de passe hachés (RGPD) |
| Envoi de fichiers (`multipart/form-data`, `MultipartFile`) | `DonController`, `StockagePhotosService` | photos des dons |
| `ResponseEntity` | `PhotoReponse`, export CSV du `TableauDeBordController` | renvoyer un fichier (photo, CSV) au lieu d'une page |
| Héritage JPA (`SINGLE_TABLE`) | `Utilisateur` | `Client` et `Administrateur` héritent d'`Utilisateur` comme dans le diagramme |
| `RedirectAttributes` (messages « flash ») | contrôleurs du serveur 2 | afficher un message après `redirect:` (le cours redirige sans message) |
| `record` Java | DTO de `commun/`, `ResultatCommande`, `TableauDeBord` | objets de données JSON sans code répétitif ; les JSP les lisent comme des beans |
| `request.changeSessionId()` | `SessionUtilisateur` | nouvelle session à la connexion (sécurité) |
| Cookie `HttpOnly` / `SameSite` | `PageController`, `application.properties` | cookies non lisibles par un script |
| JSTL `fmt` / `fn` | JSP | prix au format français (12,99 €), dates, échappement |
| Polices hébergées (`@font-face`) | `style.css`, `static/polices/` | pas d'appel à un site extérieur (RGPD) |
| Petit JavaScript (`sessionStorage`, `scrollTo`) | `js/curseur.js`, `js/site.js` | doubles curseurs, position gardée après un envoi, bulles de message ; le site marche sans |

Note technique : la JSTL apporte d'anciennes versions des API EL et Servlet ; elles sont exclues dans
`serveur2-boutique/build.gradle` pour que les JSP utilisent celles de Tomcat 11 (sinon les `record`
ne sont pas lisibles en EL).

---

## 12. Écarts avec le dossier d'analyse

Le PDF du dossier (`SAE_3_01.pdf`) ne m'a pas été fourni : je me suis appuyé sur son résumé,
rangé dans `docs/Resume dossier SAE301.md`.

1. **Deux applications Spring Boot** (question laissée ouverte par le dossier).
2. **`Notification` est dans la BD 1** (serveur 1) : c'est là que l'observateur détecte le seuil ; le serveur 2 les lit par l'API.
3. **Seuil d'alerte global**, modifiable par l'admin mais **non enregistré en base** : il revient à 5 au redémarrage du serveur 1.
4. **`dureePartie`** ajouté à `Jeu` (le dossier parle de « temps de jeu moyen » comme critère de classement).
5. **`FormatJeu.LETTRES`** ajouté (cité dans le rapport, absent des diagrammes).
6. **`SocieteJeu`** identifiée par `idSociete` (diagramme de conception), pas par `siret` (modèle d'analyse).
7. **Identifiants `Long`** générés par la base au lieu de `String`.
8. Les méthodes d'**`Administrateur`** sont dans des services (`AdministrationService`, `ServiceDon`), et `seDeconnecter` dans `SessionUtilisateur`.
9. **Le panier n'est pas en base** et n'est pas lié à un `Client` : il est en session (le visiteur doit pouvoir en avoir un).
10. Attributs ajoutés : `Commande` (`reduction`, `pointsUtilises`, `pointsGagnes`), `FicheDon` (`editeur`, `prixAchat`, `piecesManquantes`, `prixValide`, `etiquetteSuivi`, plusieurs photos), `Utilisateur.dateConsentement`.
11. **`CritereAge`** : « filtre par seuil minimum » interprété comme « jeux jouables à partir de cet âge » (âge minimum du jeu ≤ âge choisi).
12. **Thématique** : une seule à la fois dans le filtre (liste déroulante).
13. **Pas de filtre par date** de parution : seulement le tri du plus récent au plus ancien.
14. **Pas de Composite pour les lots** (voir §4).
15. **Avis** autorisés dès que la commande est payée (`PAYEE` ou `EXPEDIEE`) : la livraison n'est pas suivie.
16. Une commande `EN_COURS` jamais payée **garde son stock** jusqu'à ce que le client ou l'admin l'annule (pas d'expiration automatique).
17. **Droit à l'oubli** : anonymisation (pas de suppression) pour garder les factures, comme le dossier le prévoit.
18. **Clé d'API** entre les serveurs (non prévue au dossier).
19. **Tableau de bord** : export CSV seulement (pas de PDF).
20. Les commandes de démonstration du `DataSeeder` du serveur 2 **ne décrémentent pas** le stock du serveur 1 (les deux bases sont remplies séparément).
21. **Cartes cadeaux** : non implémentées (statut « à clarifier » dans le dossier). **Location, transfert de points, déductions en cascade, démo jouable** : rejetés par le dossier, non faits.
22. **Images** provisoires en SVG (voir §8).
23. **Points de fidélité arrondis à l'euro supérieur** (25,98 € → 260 points) : demande des fondateurs de la boutique,
    le dossier disait seulement « 10 points par euro dépensé ».
24. **Quantité d'un jeu dans le panier limitée à son stock** (plus de plafond fixe de 10 exemplaires).
