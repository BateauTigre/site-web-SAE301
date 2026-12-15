# Crédits et licences des fichiers non écrits en code

## Polices (dossier `serveur2-boutique/src/main/resources/static/polices/`)

Les polices sont copiées dans le projet (format `woff2`, sous-ensemble latin) pour ne dépendre
d'aucun site extérieur au chargement des pages.

| Fichier | Police | Auteurs | Licence |
|---|---|---|---|
| `bitter-latin.woff2` | Bitter (titres, graisses 600 à 800) | Huerta Tipográfica | SIL Open Font License 1.1 |
| `atkinson-400.woff2`, `atkinson-700.woff2`, `atkinson-400-italique.woff2` | Atkinson Hyperlegible (texte) | Braille Institute of America, Applied Design Works | SIL Open Font License 1.1 |

La licence SIL OFL 1.1 autorise l'usage, la copie et la redistribution des polices avec un logiciel,
y compris commercial, tant que les polices ne sont pas vendues seules. Texte de la licence :
<https://openfontlicense.org>.

## Images

| Fichier(s) | Origine |
|---|---|
| `static/images/jeux/*.svg` | illustrations **provisoires** dessinées pour le projet (motif selon le format du jeu + titre). Elles ne reproduisent aucune boîte de jeu du commerce. À remplacer par de vraies images autorisées (voir README, section 8). |
| `static/images/jeux/a-venir.svg` | illustration provisoire « image à venir », faite pour le projet |
| `static/images/favicon.svg` | icône du site (face de dé), faite pour le projet |
| Icônes de l'interface (panier, compte, alerte...) | dessinées à la main en SVG dans `fragments/entete.jspf`, faites pour le projet |

Aucune image n'est chargée depuis un site extérieur.

Si l'équipe ajoute une image venant d'ailleurs (photo d'éditeur, image sous licence Creative Commons...),
l'ajouter dans ce tableau avec son auteur, sa source et sa licence.

## Données du catalogue

Les titres, éditeurs et dates de parution du `DataSeeder` du serveur 1 servent à la démonstration ;
les valeurs marquées « À VÉRIFIER » dans le code sont à contrôler. Les descriptions des jeux sont
rédigées pour le projet. Les prix et les stocks sont fictifs.

Les comptes, commandes, avis et dons de démonstration (serveur 2) sont fictifs.
