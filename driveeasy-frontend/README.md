# DriveEasy - Frontend Angular

Application Angular 22 standalone consommant les APIs uniquement via la passerelle `http://localhost:8080`.

## Prérequis

- Node.js 24+
- npm 11+
- Backend DriveEasy démarré

## Installation et lancement

```powershell
npm install
npm start
```

Ouvrir `http://localhost:4200`.

## Pages

- `/`: site vitrine et sélection de véhicules
- `/dashboard`: indicateurs et activité récente du backend
- `/vehicules`: catalogue des véhicules
- `/clients`: tableau des clients
- `/locations`: liste des locations

Dans l’espace agent, les véhicules et les clients peuvent être créés, consultés, modifiés et supprimés. Les locations peuvent être créées, démarrées, retournées ou annulées selon leur statut. La modification et la suppression directe des locations ne sont pas proposées par l’API.
