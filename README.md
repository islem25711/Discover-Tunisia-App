# Discover Tunisia

Application Android de découverte des sites touristiques de la Tunisie, développée avec *Android Studio* (Java) et une base de données locale *SQLite*.

## Fonctionnalités

- *Accueil*: nom de l'application, photo de couverture et accès rapide aux sections principales.
- *Liste des sites*: affichage de 8 sites touristiques avec image, nom, gouvernorat et catégorie.
- *Détails d'un site*: image, description, gouvernorat, catégorie.
- *Recherche et filtres*: recherche par nom, filtre par gouvernorat et par catégorie, message « Aucun site trouvé » si la liste est vide.
- *Favoris*: ajout et suppression d'un site, conservation après fermeture de l'application.
- *Itinéraires*: création et suppression d'un itinéraire, ajout et retrait de sites, changement de l'ordre des sites, conservation après fermeture de l'application.
- *Localisation*: ouverture de la position du site dans Google Maps à partir de ses coordonnées.

## Base de données SQLite

| Table | Contenu |
|---|---|
| Sites | Informations des sites (nom, gouvernorat, catégorie, description, image, latitude, longitude) |
| Favorites | Sites favoris |
| Itineraries | Noms des itinéraires |
| ItinerarySites | Sites de chaque itinéraire et leur ordre |

## Structure du projet

- MainActivity: écran d'accueil
- SiteListActivity: liste des sites, recherche et filtres
- SiteDetailActivity: détails d'un site
- FavoritesActivity: liste des favoris
- ItinerariesActivity: liste des itinéraires
- ItineraryDetailActivity: sites d'un itinéraire et réorganisation
- DatabaseHelper: création de la base et requêtes SQLite
- Site, Itinerary: classes de données

## Installation

1. Cloner le dépôt.
2. Ouvrir le projet avec Android Studio.
3. Attendre la synchronisation Gradle.
4. Connecter un téléphone Android (débogage USB activé) ou lancer un émulateur.
5. Cliquer sur *Run*.

## Équipe

- islem gamoudi
- ameny rouid
- hadil issaoui
- khawla chabka

## Technologies

Java, Android Studio, SQLite, GitHub.