# Yoga App

Application de gestion de séances de yoga composée d’une API Spring Boot, d’une interface Angular et d’une base MySQL. L’interface est servie par Angular sur le port `4200`, l’API sur le port `8080`. Le proxy Angular transmet les appels `/api` à l’API.

## Prérequis

- JDK 21
- Maven 3.9.3 ou plus récent
- Docker avec Docker Compose
- Node.js et npm compatibles avec Angular 19
- Chrome si vous lancez les tests end-to-end en mode CI

## Installer et lancer l’application

1. Vérifiez la configuration du back dans `back/.env`. Elle doit définir `DB_USER`, `DB_PASSWORD`, `DB_HOST`, `DB_PORT`, `DB_NAME` et `TOKEN_SECRET`. Adaptez ces paramètres à votre environnement et ne partagez pas les valeurs sensibles.
2. Dans un terminal, démarrez l’API depuis le dossier `back` :

   ```bash
   cd back
   mvn spring-boot:run
   ```

   Spring Boot démarre le service MySQL défini dans `back/compose.yaml`, puis l’API écoute sur `http://localhost:8080`.
3. Dans un second terminal, installez et démarrez l’interface :

   ```bash
   cd front
   npm ci
   npm start
   ```

4. Ouvrez [http://localhost:4200](http://localhost:4200), puis créez un compte depuis l’application et connectez-vous.

Les comptes créés par l’inscription sont des comptes standards. Pour essayer les fonctions réservées à l’administrateur, exécutez le script local `back/src/main/resources/sql/insert_user.sql` dans la base MySQL. Il crée le compte de démonstration `yoga@studio.com` (mot de passe `test!1234`).

Pour arrêter les services, interrompez les commandes dans leurs terminaux. Pour les détails de chaque composant, consultez les README du [back](back/README.md) et du [front](front/README.md).

## Lancer les tests du back

Les tests unitaires utilisent Mockito. Les tests d’intégration chargent le contexte Spring et utilisent H2 ; ils ne nécessitent donc pas de démarrer MySQL ou Docker.

Depuis le dossier `back` :

```bash
cd back
mvn test
```

Pour lancer les tests, générer le rapport JaCoCo et vérifier les seuils de couverture :

```bash
cd back
mvn verify
```

## Consulter la couverture du back

Après `mvn test` ou `mvn verify`, ouvrez le rapport HTML :

```text
back/target/site/jacoco/index.html
```

JaCoCo contrôle chaque classe incluse à **80 % minimum** pour les instructions, branches, lignes, méthodes et complexité. Les packages contenant les DTO (`dto`, `payload.request` et `payload.response`) sont exclus du rapport et du contrôle.

## Lancer les tests du front

Depuis le dossier `front` :

```bash
cd front
npm test
```

Pour générer le rapport de couverture Jest :

```bash
cd front
npm test -- --coverage
```

Le rapport HTML est généré dans `front/coverage/jest/lcov-report/index.html`.

## Lancer les tests end-to-end du front

Démarrez d’abord l’API avec MySQL, puis, depuis `front`, exécutez Cypress en mode CI :

```bash
cd front
npm run e2e:ci
```

Après l’exécution instrumentée, générez le rapport de couverture Cypress/Istanbul :

```bash
cd front
npm run e2e:coverage
```

Le rapport HTML est disponible dans `front/coverage/lcov-report/index.html`.
