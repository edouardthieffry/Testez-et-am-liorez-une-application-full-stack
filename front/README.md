# Front-end Yoga App

Interface Angular 19. Le serveur de développement écoute sur le port `4200` et le proxy de développement redirige les appels `/api` vers l’API sur `localhost:8080`.

## Installation et démarrage

Prérequis : Node.js et npm compatibles avec Angular 19. Depuis le dossier `front` :

```bash
npm ci
npm start
```

Ouvrez [http://localhost:4200](http://localhost:4200). L’API doit être lancée séparément ; voir [les instructions du back](../back/README.md).

## Tests unitaires et rapport Jest

Lancer les tests unitaires :

```bash
npm test
```

Générer le rapport de couverture Jest :

```bash
npm test -- --coverage
```

Le rapport HTML est créé dans `coverage/jest/lcov-report/index.html`. La configuration Jest fixe un seuil global de 80 % pour les instructions.

## Tests end-to-end et rapport Cypress

Avec l’API démarrée, exécuter les tests Cypress en mode CI :

```bash
npm run e2e:ci
```

La commande utilise le build instrumenté pour la couverture. Après l’exécution, générer le rapport Istanbul :

```bash
npm run e2e:coverage
```

Le rapport HTML est créé dans `coverage/lcov-report/index.html`. La commande `npm run e2e` lance Cypress en mode interactif.
