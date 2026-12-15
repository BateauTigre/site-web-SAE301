# Performance : mesurer les temps de réponse et la montée en charge

Document pour la ressource R3.02 (mesures de performance). Il dit **comment mesurer** ; les chiffres
sont à relever par l'équipe sur ses propres machines (ils changent d'un ordinateur à l'autre).

Les outils marqués **(hors cours)** ne sont pas vus en R3.01 ; ils sont facultatifs.

---

## 1. Limiter les appels entre les serveurs

Le dossier signale la latence réseau entre les deux serveurs. Le code est organisé pour qu'une page
fasse **au plus un appel** au serveur 1, et toujours au même endroit (`CatalogueClient`) :

| Page ou action (serveur 2) | Appels au serveur 1 |
|---|---|
| Accueil `/` (nouveautés + tendances) | 1 (`GET /api/jeux`), les tendances sont calculées avec la BD 2 |
| Catalogue `/catalogue` (filtres + listes du formulaire) | 1 (`GET /api/jeux` renvoie aussi catégories, formats et bornes des curseurs) |
| Fiche `/jeux/{id}` (avec extensions et distinctions) | 1 (`GET /api/jeux/{id}`) ; les avis viennent de la BD 2 |
| Panier `/panier`, Mon compte, factures | 0 (titre et prix gardés dans la session ou la commande) |
| Ajouter au panier, changer une quantité | 1 (prix et stock à jour) |
| Valider la commande | 1 (`POST /api/stock/reservations` avec **toutes** les lignes d'un coup) |
| Admin : accueil | 1 (`GET /api/alertes`) |
| Admin : tableau de bord | 2 (jeux pour la valeur du stock + alertes) |

Autres choix pour la performance :

- La recherche du serveur 1 charge les jeux avec leurs associations en **une requête SQL**
  (`JeuRepository.findAllAvecDetails`, `JOIN FETCH`) au lieu d'une requête par jeu.
- Délais d'attente courts vers le serveur 1 (2 s connexion, 5 s lecture, dans `application.properties`) :
  un serveur 1 lent ne bloque pas le serveur 2 indéfiniment.
- `spring.jpa.open-in-view=false` : la connexion à la base est rendue dès la fin du service.
- Images en SVG (quelques Ko), une seule feuille CSS, un seul petit script, polices en `woff2`.
  Spring Boot sert ces fichiers statiques et le navigateur les garde en cache.

---

## 2. Mesurer le temps d'une page

### a. Avec le navigateur (le plus simple)

Ouvrir les outils de développement (`F12`), onglet **Réseau**, cocher « Désactiver le cache »,
recharger la page. La colonne « Temps » donne le temps de la page JSP et de chaque fichier ;
la ligne de la page (type « document ») est le temps du serveur 2 **plus** son appel au serveur 1.

### b. Avec curl (répétable, pour un tableau de résultats)

Temps total d'une page du serveur 2 (les deux serveurs lancés) :

```bash
curl -s -o /dev/null -w "%{http_code} %{time_total}s\n" http://localhost:8080/catalogue
```

Temps de l'appel au serveur 1 seul (même requête que celle faite par le serveur 2) :

```bash
curl -s -o /dev/null -w "%{http_code} %{time_total}s\n" -H "X-Cle-Api: sae301-cle-de-demo" http://localhost:8081/api/jeux
```

La différence entre les deux donne à peu près le temps propre au serveur 2 (JSP, base 2).

Répéter 20 fois pour avoir une moyenne (la toute première requête est plus lente : chargement des
classes et compilation des JSP, il faut la mettre à part) :

```bash
for i in $(seq 1 20); do curl -s -o /dev/null -w "%{time_total}\n" http://localhost:8080/catalogue; done
```

Pages à mesurer conseillées : `/`, `/catalogue`, `/catalogue?age=8&joueursMin=2&joueursMax=4&tri=prix`,
`/jeux/48`, et la même chose **serveur 1 arrêté** (le délai d'attente doit rester court).

### c. Mémoire (hors cours)

Le JDK contient `jconsole` : lancer `jconsole` pendant que le serveur tourne, choisir le processus
`BoutiqueApplication` ou `CatalogueApplication` et lire l'onglet « Mémoire ». VisualVM (à installer)
donne la même chose plus en détail.

---

## 3. Montée en charge : réservations en parallèle

Le risque principal est la **survente** : deux clients achètent en même temps le dernier exemplaire.
Le serveur 1 verrouille chaque jeu pendant la réservation (`SELECT ... FOR UPDATE`).

### a. Test automatique (déjà dans le projet)

`serveur1-catalogue/src/test/java/.../service/StockServiceTest.java` contient :

- `deuxDemandesConcurrentesUneSeuleReussit` : deux réservations de 4 exemplaires partent en même
  temps sur un jeu qui en a 5 ; exactement une réussit, il reste 1 exemplaire.
- `monteeEnChargeReservationsParalleles` : **30 réservations d'un exemplaire lancées en parallèle**
  (10 fils d'exécution) sur un jeu qui en a 20 ; on vérifie 20 réussites, stock final 0, et le temps
  total est affiché.

Lancer seulement ces tests et lire le temps :

```bash
./gradlew :serveur1-catalogue:test --tests '*StockServiceTest' -i | grep "\[PERF\]"
```

La ligne affichée ressemble à `[PERF] 30 réservations parallèles en 85 ms` (valeur variable selon la machine).
Pour une charge plus forte, changer `nbDemandes`, le stock de départ et le nombre de fils dans le test.

Le rapport HTML de tous les tests (durée de chaque test) est dans
`serveur1-catalogue/build/reports/tests/test/index.html` après `./gradlew test`.

### b. Sur les serveurs lancés, avec curl en parallèle

Envoyer 30 demandes de réservation **en même temps** directement à l'API du serveur 1
(jeu 10 = Dr Maboule, 3 exemplaires au démarrage) : seules 3 doivent réussir (code 200),
les autres reçoivent 409 (stock insuffisant). Attention : ces réservations ne sont pas liées
à une commande, il faut relancer le serveur 1 ensuite pour retrouver le stock de départ.

```bash
seq 1 30 | xargs -P 30 -I{} curl -s -o /dev/null -w "%{http_code}\n" -H "X-Cle-Api: sae301-cle-de-demo" -H "Content-Type: application/json" -d '{"lignes":[{"idJeu":10,"quantite":1}]}' http://localhost:8081/api/stock/reservations | sort | uniq -c
```

Résultat attendu : `3 200` et `27 409`.

### c. Outils de charge plus complets (hors cours)

Apache JMeter (interface graphique) ou `ab` (Apache Bench, en ligne de commande) envoient des
centaines de requêtes et calculent temps moyen, médian et 95e centile. Exemple avec `ab`,
100 requêtes dont 10 en parallèle sur le catalogue :

```bash
ab -n 100 -c 10 http://localhost:8080/catalogue
```

Avec H2 en mémoire, les chiffres sont optimistes : pour la soutenance, refaire les mesures avec
MariaDB (voir le README, « Passer à MariaDB »).
