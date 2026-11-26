# DriveEasy — Documentation du site

DriveEasy est un prototype de plateforme de location de véhicules en Tunisie. Il comprend un site vitrine et un espace agent, réalisés avec Angular, ainsi qu’un backend composé de microservices Spring Boot.

## Sommaire

- [Fonctionnalités du site](#fonctionnalités-du-site)
- [Pages et navigation](#pages-et-navigation)
- [Architecture technique](#architecture-technique)
- [API](#api)
- [Règles métier](#règles-métier)
- [Installation et lancement](#installation-et-lancement)
- [Données et limites actuelles](#données-et-limites-actuelles)

## Fonctionnalités du site

### Site vitrine

La page d’accueil présente DriveEasy, ses services et une sélection de véhicules avec leur catégorie, leur transmission, leur carburant et leur prix journalier. Les véhicules affichés proviennent de l’API lorsqu’elle renvoie des données ; sinon, une sélection de démonstration est affichée.

La page comprend également :

- des liens vers la flotte, les services et la présentation de l’entreprise ;
- une bande de recherche/réservation avec lieu et dates préremplis ;
- des informations sur la réservation rapide, les tarifs et l’assistance.

La bande de recherche et les liens de réservation sont actuellement des éléments de présentation : ils ne créent pas de réservation.

### Espace agent

L’espace agent est accessible depuis le bouton **Espace agent**. Il donne accès aux pages suivantes :

- **Tableau de bord** : nombre de véhicules et de clients, véhicules disponibles, locations en cours, chiffre d’affaires, taux d’occupation et dernières locations.
- **Véhicules** : catalogue avec immatriculation, caractéristiques, statut et tarif journalier.
- **Clients** : liste avec nom, CIN, email, téléphone et catégorie.
- **Locations** : liste des locations, avec client, véhicule, dates, statut et montant.

Les véhicules et les clients peuvent être créés, consultés, modifiés et supprimés depuis l’espace agent. Les locations peuvent être créées, démarrées, retournées ou annulées selon leur statut. L’API ne propose pas de modification ni de suppression directe d’une location.

## Pages et navigation

| URL | Page |
|---|---|
| `/` | Site vitrine et sélection de véhicules |
| `/a-propos` | Page d’accueil (la même vue est utilisée) |
| `/dashboard` | Tableau de bord agent |
| `/vehicules` | Catalogue des véhicules |
| `/clients` | Liste des clients |
| `/locations` | Liste des locations |
| Toute autre URL | Redirection vers `/dashboard` |

## Architecture technique

### Frontend

- Angular 22, composants standalone et Angular Router.
- Le client HTTP commun est défini dans `driveeasy-frontend/src/app/api.service.ts`.
- L’interface appelle la passerelle à `http://localhost:8080/api`.
- Adresse locale de développement : `http://localhost:4200`.

### Backend

Les services communiquent via Eureka et sont accessibles depuis le navigateur par l’intermédiaire de l’API Gateway.

| Composant | Port | Rôle |
|---|---:|---|
| Service Registry (Eureka) | 8761 | Découverte des services |
| Config Server | 8888 | Configuration partagée depuis `config-repo/` |
| Service véhicules | 8081 | Catalogue et gestion des véhicules |
| Service clients | 8082 | Profils et éligibilité des clients |
| Service locations | 8083 | Réservations, retours et statistiques |
| API Gateway | 8080 | Point d’entrée HTTP et routage des API |
| Zipkin | 9411 | Traces distribuées |

La passerelle transfère les chemins `/api/vehicules/**`, `/api/clients/**` et `/api/locations/**` vers les services correspondants. CORS est configuré pour le frontend local sur les ports 4200.

## API

Les exemples ci-dessous utilisent la base `http://localhost:8080/api`. Les identifiants sont des UUID. Les dates suivent le format ISO `YYYY-MM-DD`.

### Véhicules — `/vehicules`

| Méthode et chemin | Description |
|---|---|
| `GET /vehicules` | Liste les véhicules. Filtres facultatifs : `categorie`, `carburant`, `statut`, `prixMax`. |
| `GET /vehicules/{id}` | Consulte un véhicule. |
| `POST /vehicules` | Crée un véhicule. |
| `PUT /vehicules/{id}` | Remplace les données d’un véhicule. |
| `DELETE /vehicules/{id}` | Supprime un véhicule, sauf s’il est loué. |
| `PATCH /vehicules/{id}/statut` | Modifie son statut avec le corps `{"statut":"DISPONIBLE"}`, `LOUE` ou `MAINTENANCE`. |
| `GET /vehicules/disponibles?dateDebut=YYYY-MM-DD&dateFin=YYYY-MM-DD` | Retourne les véhicules marqués disponibles. |

Champs principaux : `immatriculation`, `marque`, `modele`, `annee`, `couleur`, `carburant`, `boite`, `nbPlaces`, `kilometrage`, `prixJournalier`, `statut`, `imageUrl`.

### Clients — `/clients`

| Méthode et chemin | Description |
|---|---|
| `GET /clients` | Liste les clients. Filtres facultatifs : `nom`, `cin`, `email`. |
| `GET /clients/{id}` | Consulte un client. |
| `POST /clients` | Crée un client. |
| `PUT /clients/{id}` | Met à jour un client. |
| `DELETE /clients/{id}` | Supprime un client s’il n’a pas de location active. |
| `GET /clients/{id}/eligibilite` | Vérifie l’âge minimal et la validité du permis. |
| `PATCH /clients/{id}/categorie` | Modifie la catégorie avec `{"categorieClient":"STANDARD"}`, `FIDELE` ou `VIP`. |
| `PATCH /clients/{id}/active?value=true` | Modifie l’indicateur d’activité du client. |

Champs principaux : `cin`, `nom`, `prenom`, `dateNaissance`, `email`, `telephone`, `adresse`, `numeroPermis`, `dateExpirationPermis`, `categorieClient`.

### Locations — `/locations`

| Méthode et chemin | Description |
|---|---|
| `GET /locations` | Liste paginée. Filtres facultatifs : `statut`, `client`, `vehicule`, `dateDebut`, `dateFin`. Pagination : `page` (défaut 0), `size` (défaut 20). |
| `GET /locations/{id}` | Consulte une location et tente de récupérer ses références client et véhicule. |
| `POST /locations` | Crée une réservation après vérification du client, du véhicule et de la période. |
| `POST /locations/simulation` | Estime le prix sans créer la réservation. |
| `PATCH /locations/{id}/depart` | Démarre une réservation ; `kmDepart` est facultatif. |
| `PATCH /locations/{id}/retour` | Enregistre le retour avec `{"kmRetour":12345}`. |
| `PATCH /locations/{id}/annulation` | Annule une réservation encore réservée. |
| `GET /locations/statistiques` | Retourne le chiffre d’affaires, les locations en cours, le taux d’occupation et les véhicules les plus loués. |

La création et la simulation attendent un corps contenant `clientId`, `vehiculeId`, `dateDebut` et `dateFinPrevue`. La liste renvoie notamment `content`, `page`, `size` et `totalElements`.

Les statuts possibles sont `RESERVEE`, `EN_COURS`, `TERMINEE` et `ANNULEE`. Le frontend affiche ces valeurs directement.

## Règles métier

- Un client est éligible s’il a au moins 21 ans et un permis dont la date d’expiration est future.
- Une réservation exige un véhicule disponible et une période valide, qui ne chevauche pas une autre réservation du même véhicule.
- Le montant est calculé à partir du tarif journalier et du nombre de jours (au moins un jour). Les catégories `FIDELE` et `VIP` bénéficient respectivement de coefficients de 0,95 et 0,90.
- Le retour en retard ajoute une pénalité calculée à 1,5 fois le tarif journalier par jour de retard.
- Après un retour, la catégorie client est actualisée selon le nombre de locations terminées : `FIDELE` à partir de 5, `VIP` à partir de 15, sinon `STANDARD`.

## Installation et lancement

### Prérequis

- Node.js 24 ou plus et npm 11 ou plus.
- JDK 21 et Maven 3.9 ou plus.
- Docker Desktop pour Zipkin.

### Démarrer le backend

Depuis `driveeasy-backend`, lancer Zipkin puis démarrer les services dans des terminaux distincts :

```powershell
docker compose up -d
mvn spring-boot:run -pl service-registry
mvn spring-boot:run -pl config-server
mvn spring-boot:run -pl vehicule-service
mvn spring-boot:run -pl client-service
mvn spring-boot:run -pl location-service
mvn spring-boot:run -pl api-gateway
```

### Démarrer le frontend

Depuis `driveeasy-frontend` :

```powershell
npm install
npm start
```

Puis ouvrir `http://localhost:4200`.

### Vérifier le backend

```powershell
curl http://localhost:8761
curl http://localhost:8080/api/vehicules
curl http://localhost:8080/api/clients
curl http://localhost:8080/api/locations/statistiques
```

## Données et limites actuelles

- Les services backend initialisent des données de démonstration au démarrage : cinq véhicules, quatre clients et trois locations. Le README backend indique également 300 TND de chiffre d’affaires de démonstration.
- Les données sont conservées en mémoire et réinitialisées au redémarrage des services.
- Les données sont stockées en mémoire : les ajouts, modifications et suppressions sont perdus au redémarrage du service concerné.
- L’interface de gestion des locations suit le cycle métier disponible dans l’API ; elle ne permet pas de modifier ou de supprimer directement une location.
- Le formulaire visuel de recherche de la page d’accueil ne lance pas une recherche réelle et ne réserve pas de véhicule.
- Certaines images de la vitrine sont chargées depuis Unsplash. Les images du catalogue agent ne sont pas affichées.
- Aucun mécanisme d’authentification n’est configuré dans le prototype.

