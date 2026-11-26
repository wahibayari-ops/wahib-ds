# DriveEasy - Backend

Prototype Spring Boot 3 / Spring Cloud pour la plateforme de location de véhicules.

## Prérequis

- JDK 21
- Maven 3.9+
- Docker Desktop

## Architecture

| Composant | Port |
|---|---:|
| Eureka Server | 8761 |
| Config Server | 8888 |
| vehicule-service | 8081 |
| client-service | 8082 |
| location-service | 8083 |
| API Gateway | 8080 |
| Zipkin | 9411 |

## Données de démonstration

Au démarrage:
- cinq véhicules: Peugeot 208, Hyundai Tucson, Kia Rio, Fiat Tipo et Mercedes Classe C;
- quatre clients de démonstration;
- trois locations: une réservée, une en cours et une terminée;
- 300 TND de chiffre d'affaires de démonstration.

## Démarrage

Dans des terminaux distincts:

```powershell
docker compose up -d
mvn spring-boot:run -pl service-registry
mvn spring-boot:run -pl config-server
mvn spring-boot:run -pl vehicule-service
mvn spring-boot:run -pl client-service
mvn spring-boot:run -pl location-service
mvn spring-boot:run -pl api-gateway
```

Chaque commande doit être exécutée depuis ce dossier.

## Tests rapides

```powershell
curl http://localhost:8761
curl http://localhost:8080/api/vehicules
curl http://localhost:8080/api/clients
curl http://localhost:8080/api/locations/statistiques
```

Le Config Server expose les fichiers depuis `config-repo/`. Les données sont conservées uniquement en mémoire et réinitialisées au redémarrage des services.
