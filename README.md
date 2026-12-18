# Yoga App

Application web de réservation de séances de yoga, composée d'un front-end Angular et d'une API Spring Boot sécurisée par JWT. Le back-end utilise MySQL en environnement local.

## Sommaire

- [Prérequis](#prérequis)
- [Installation et lancement](#installation-et-lancement)
- [Tests](#tests)
- [Rapports de couverture](#rapports-de-couverture)
- [Seuils de couverture configurés](#seuils-de-couverture-configurés)

## Prérequis

- JDK 21
- Maven 3.9.3 ou ultérieur
- Docker Desktop et Docker Compose
- Node.js et npm

Angular CLI est appelé via les scripts npm du projet : il n'est pas nécessaire de l'installer globalement.

## Installation et lancement

### Back-end et base de données

Le fichier `back/.env` fournit les valeurs utilisées par `back/compose.yaml` et `back/src/main/resources/application.yml` : `DB_USER`, `DB_PASSWORD`, `DB_HOST`, `DB_PORT`, `DB_NAME` et `TOKEN_SECRET`. Ces valeurs sont propres à l'environnement local ; ne les réutilisez pas en production.

Démarrez Docker Desktop, puis depuis la racine du dépôt :

```bash
cd back
mvn spring-boot:run
```

Spring Boot démarre l'application sur le port `8080` et utilise Docker Compose pour démarrer le service MySQL nommé `back_mysql`. La base et les identifiants sont paramétrés par les variables d'environnement ci-dessus. Le schéma est géré par Hibernate (`ddl-auto: update`). Aucun fichier `data.sql` n'est présent dans le projet : les utilisateurs et enseignants de démonstration ne sont donc pas insérés automatiquement.

L'API est disponible à l'adresse `http://localhost:8080`. La collection Postman se trouve dans `back/postman/yoga.postman_collection.json`.

### Front-end

Dans un autre terminal, depuis la racine :

```bash
cd front
npm install
npm run start
```

L'application est disponible sur `http://localhost:4200`. Le serveur Angular utilise `front/proxy.conf.json` pour transmettre les requêtes `/api` à `http://localhost:8080`.

## Tests

### Back-end

Depuis `back/` :

```bash
mvn clean test
```

Les tests sont exécutés avec Spring Boot Test ; les tests d'intégration API configurent une base H2 en mémoire. Maven indique le résultat et les détails des tests dans `back/target/surefire-reports/`.

### Front-end

Depuis `front/`, lancer les tests unitaires et d'intégration avec Jest :

```bash
npm test
```

Les tests end-to-end Cypress utilisent la configuration du projet et démarrent le serveur Angular configuré par le builder Cypress. Pour le mode interactif :

```bash
npm run e2e
```

Pour lancer Cypress directement en mode interactif ou headless :

```bash
npm run cypress:open
npm run cypress:run
```

Les tests E2E visent `http://localhost:4200` et nécessitent que l'API soit accessible sur `http://localhost:8080`.

## Rapports de couverture

### Back-end — JaCoCo

Depuis `back/` :

```bash
mvn clean verify
```

Cette commande exécute les tests, produit le rapport et applique le contrôle JaCoCo. Le rapport HTML est généré dans `back/target/site/jacoco/index.html`.

Les DTO et objets des packages `dto`, `payload/request` et `payload/response` sont exclus du rapport et du contrôle.

## Seuils de couverture configurés

- **Back-end** : JaCoCo applique un minimum de 80 % par classe pour les compteurs class, instruction, branche, ligne, méthode et complexité. Ces règles sont déclarées dans `back/pom.xml` et contrôlées par `mvn verify`.
- **Front-end Jest** : seuil global de 80 % pour les statements, branches, fonctions et lignes, dans `front/jest.config.js`. `npm run test:coverage` collecte tous les fichiers TypeScript applicatifs sous `front/src/app` et échoue si un seuil n'est pas atteint.
- **Front-end Cypress/NYC** : `npm run e2e:coverage` produit un rapport distinct limité au code exécuté par les tests E2E et vérifie aussi un seuil global de 80 % pour les statements, branches, fonctions et lignes.
