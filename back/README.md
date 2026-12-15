# Back-end Yoga App

API REST Spring Boot 3.5, Java 21, MySQL et Spring Security/JWT. Le serveur écoute sur le port `8080`.

## Configuration et démarrage

Configurez `back/.env` avec les variables `DB_USER`, `DB_PASSWORD`, `DB_HOST`, `DB_PORT`, `DB_NAME` et `TOKEN_SECRET`. Ne partagez pas les secrets de votre environnement local.

Depuis le dossier `back` :

```bash
mvn spring-boot:run
```

Spring Boot démarre MySQL avec Docker Compose à partir de `compose.yaml`. L’API est ensuite disponible sur `http://localhost:8080`. La collection Postman se trouve dans `postman/yoga.postman_collection.json`.

L’inscription crée un compte standard. Pour tester les routes réservées aux administrateurs, exécutez `src/main/resources/sql/insert_user.sql` dans la base locale. Le script ajoute le compte de démonstration `yoga@studio.com` avec le mot de passe `test!1234`.

## Tests

```bash
mvn test
```

Les tests unitaires s’appuient sur Mockito. Les tests d’intégration utilisent `@SpringBootTest`, MockMvc et H2 ; ils peuvent s’exécuter sans service MySQL ni Docker.

## Rapport de couverture

Pour générer le rapport et vérifier les seuils JaCoCo :

```bash
mvn verify
```

Le rapport HTML se trouve dans `target/site/jacoco/index.html`. Le contrôle impose au moins 80 % par classe pour les instructions, branches, lignes, méthodes et complexité. Les packages DTO `dto`, `payload.request` et `payload.response` sont exclus.
