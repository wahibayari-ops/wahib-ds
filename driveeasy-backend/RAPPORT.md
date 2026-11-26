# DriveEasy - Rapport de projet

## Page de garde

- Projet: Plateforme de location de véhicules DriveEasy
- Module: Développement d'applications web et multimédia
- Technologies: Java 21, Spring Boot 3, Spring Cloud, Eureka, Config Server, Gateway, Zipkin, Angular 22

## Sommaire

1. Introduction
2. Analyse fonctionnelle
3. Conception
4. Architecture technique
5. Réalisation backend
6. Réalisation frontend
7. Tests et captures
8. Conclusion

## 1. Introduction

DriveEasy remplace un système vieillissant par une architecture distribuée composée de services spécialisés. Le périmètre couvre les véhicules, les clients, les locations, la facturation simplifiée et les indicateurs.

## 2. Analyse fonctionnelle

Acteurs: agent d'agence, système de facturation et services internes.

Cas principaux: ajouter ou rechercher un véhicule, vérifier un client, réserver un véhicule, démarrer une location, effectuer un retour, annuler une réservation et consulter les statistiques.

## 3. Conception

Chaque microservice utilise une architecture Controller → Service logique/Repository en mémoire. Les données échangées sont des objets DTO ou des modèles Java sérialisés en JSON. Les erreurs sont normalisées avec les codes HTTP 400, 404, 409 et 500.

## 4. Architecture technique

- Eureka Server fournit l'annuaire dynamique.
- Config Server charge les fichiers externes depuis `config-repo`.
- Les trois services métier utilisent des structures en mémoire.
- Le Gateway expose une seule porte d'entrée sur le port 8080.
- Zipkin collecte les traces distribuées.
- Le frontend appelle uniquement les routes `/api/**` du Gateway.

## 5. Réalisation backend

### vehicule-service

Gère les véhicules, les filtres, les contraintes d'immatriculation, d'année et de prix, ainsi que les changements de statut.

### client-service

Gère l'identité des clients, les documents, l'éligibilité et les catégories fidélité.

### location-service

Vérifie l'éligibilité et la disponibilité, calcule les prix et pénalités, puis orchestre les transitions de statut avec compensation.

## 6. Réalisation frontend

Angular 22 utilise des composants standalone, du routage paresseux et `HttpClient`. Les écrans disponibles sont le tableau de bord, les véhicules, les clients et les locations.

## 7. Tests et observabilité

Valider dans l'ordre Eureka, les endpoints Gateway, les codes HTTP, la traçabilité Zipkin et les captures de dashboard.

## 8. Conclusion

Les limites actuelles sont le stockage strictement mémoire et l'absence de persistance distribuée. Les améliorations possibles sont l'ajout de Redis/PostgreSQL, de OAuth2, de tests d'intégration, d'un système de messages et de toutes les écrans Angular détaillés.
