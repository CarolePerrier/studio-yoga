# Studio Yoga — Backend Java / Spring Boot

[Retour à la documentation principale](../README.md)

---

## 1. Présentation du projet

Studio Yoga est une application web full-stack de gestion et de
réservation de séances de yoga, réalisée dans le cadre du projet 4
de la formation Lead Developer Java Angular d'OpenClassrooms :

**Testez et améliorez une application full-stack.**

Le backend expose une API REST sécurisée permettant :

- L'inscription et l'authentification des utilisateurs.
- La consultation des séances de yoga.
- La consultation des enseignants.
- L'inscription et la désinscription aux séances.
- La consultation et la suppression de son compte utilisateur.
- La création, la modification et la suppression des séances
  par les administrateurs.

Le projet reprend le starter code fourni par OpenClassrooms et
intègre des améliorations relatives à l'architecture, à la
maintenabilité, à la sécurité et à la qualité logicielle.

Une stratégie de tests unitaires et d'intégration a également
été mise en place afin de vérifier les comportements applicatifs
et de prévenir les régressions.

---

## 2. Stack technique

| Technologie | Version | Rôle |
|---|---|---|
| Java — Eclipse Adoptium | 21.0.13 | Langage de développement |
| Spring Boot | 3.5.16 | Framework applicatif |
| Spring Security | 6.5.x | Authentification et autorisation |
| Spring Data JPA | 3.5.x | Accès aux données |
| Hibernate | 6.6.x | ORM |
| JJWT | 0.13.0 | Gestion des JWT |
| MapStruct | 1.6.3 | Conversion des données |
| Lombok | 1.18.32 | Génération de code |
| Maven | 3.9.16 | Build et dépendances |
| MySQL | latest | Base de développement |
| MySQL | 8.4 | Base de tests d'intégration |
| Docker Desktop | 4.102.0 | Environnement Docker |
| Docker Engine | 29.10.1 | Conteneurisation |
| Docker Compose | 5.8.1 | Orchestration locale |
| JUnit | 5 | Tests automatisés |
| Mockito | Géré par Spring Boot | Simulation des dépendances |
| MockMvc | Géré par Spring Boot | Tests des endpoints REST |
| Testcontainers | 1.21.4 | Infrastructure de tests |
| JaCoCo | 0.8.13 | Couverture du code |

Les versions exactes des dépendances Java sont définies
ou gérées dans le fichier `pom.xml`.

---

## 3. Architecture applicative

### 3.1 Architecture en couches

```text
Frontend Angular
       |
       | HTTP / JSON / JWT
       v
Spring Security
       |
       v
Controllers
       |
       v
Services <------> Mappers / DTO
       |
       v
Repositories
       |
       | Spring Data JPA / Hibernate
       v
MySQL
```

L'architecture repose sur une séparation des responsabilités
entre les différentes couches applicatives.

| Couche | Responsabilité |
|---|---|
| Controller | Réception des requêtes HTTP et construction des réponses |
| Service | Traitements métier, transactions et contrôles métier |
| Mapper | Conversion entre entités et DTO |
| Repository | Accès aux données |
| Model | Représentation des entités persistées |
| Security | Authentification et autorisation |
| Exception | Gestion centralisée des erreurs |

### 3.2 Organisation des packages

```text
src/main/java/com/openclassrooms/starterjwt/
├── configuration/
│   └── AppConfig.java
├── controllers/
│   ├── AuthController.java
│   ├── SessionController.java
│   ├── TeacherController.java
│   └── UserController.java
├── dto/
│   ├── SessionDto.java
│   ├── TeacherDto.java
│   └── UserDto.java
├── exception/
│   ├── BadRequestException.java
│   ├── GlobalExceptionHandler.java
│   └── NotFoundException.java
├── mapper/
│   ├── EntityMapper.java
│   ├── SessionMapper.java
│   ├── TeacherMapper.java
│   └── UserMapper.java
├── models/
│   ├── Session.java
│   ├── Teacher.java
│   └── User.java
├── payload/
│   ├── request/
│   └── response/
├── repository/
│   ├── SessionRepository.java
│   ├── TeacherRepository.java
│   └── UserRepository.java
├── security/
│   ├── jwt/
│   ├── services/
│   └── WebSecurityConfig.java
├── services/
│   ├── AuthService.java
│   ├── SessionService.java
│   ├── TeacherService.java
│   └── UserService.java
└── SpringBootSecurityJwtApplication.java
```

### 3.3 Conversion des données

Les DTO permettent de dissocier les données exposées par
l'API REST des entités persistées en base de données.

MapStruct assure la génération des implémentations des mappers
à partir des interfaces de conversion.

Les mappers sont utilisés dans les services afin de limiter
les responsabilités des controllers à la gestion des échanges HTTP.

```text
Requête HTTP
     |
Controller
     |
Service
     |
     +--> Mapper : DTO vers entité
     |
     +--> Repository : persistance
     |
     +--> Mapper : entité vers DTO
     |
Controller
     |
Réponse HTTP
```

Cette organisation contribue à la séparation des responsabilités,
à la maintenabilité et à la testabilité du code.

---

## 4. Prérequis

- JDK 21.
- Maven 3.9.3 ou supérieur.
- Git.
- Docker avec Docker Compose.
- IntelliJ IDEA ou un autre IDE Java, facultatif.
- Postman, facultatif pour les tests manuels de l'API.

Vérifier les installations :

```bash
java -version
mvn -version
git --version
docker --version
docker compose version
```

---

## 5. Installation

Cloner le dépôt GitHub :

```bash
git clone https://github.com/CarolePerrier/studio-yoga.git
cd studio-yoga
cd back
```

---

## 6. Configuration des variables d'environnement

Créer un fichier `.env` à partir du fichier `.env.example`.

Sous Windows PowerShell :

```powershell
Copy-Item .env.example .env
```

Sous Linux ou macOS :

```bash
cp .env.example .env
```

Renseigner les variables suivantes :

| Variable | Description |
|---|---|
| TOKEN_SECRET | Clé secrète JWT encodée en Base64 |
| DB_USER | Utilisateur MySQL |
| DB_PASSWORD | Mot de passe MySQL |
| DB_HOST | Hôte MySQL |
| DB_PORT | Port MySQL externe |
| DB_NAME | Nom de la base de données |

Exemple de configuration :

```dotenv
TOKEN_SECRET=CHANGE_ME
DB_USER=user_test
DB_PASSWORD=CHANGE_ME
DB_HOST=localhost
DB_PORT=3307
DB_NAME=test
```

Remplacer les valeurs `CHANGE_ME` avant le démarrage.

### 6.1 Génération de la clé JWT

La clé JWT doit contenir au minimum 64 octets après décodage
Base64 afin d'être compatible avec l'algorithme HS512.

Sous PowerShell :

```powershell
$bytes = New-Object byte[] 64
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Sous Linux ou macOS, avec OpenSSL :

```bash
openssl rand -base64 64
```

Reporter la clé générée dans la variable `TOKEN_SECRET`
du fichier `.env`, sur une seule ligne.

### 6.2 Chargement des variables d'environnement

Pour un démarrage depuis PowerShell :

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^([A-Za-z_][A-Za-z0-9_]*)=(.*)$') {
        [Environment]::SetEnvironmentVariable(
            $matches[1],
            $matches[2],
            'Process'
        )
    }
}
```

Pour un démarrage depuis IntelliJ IDEA, configurer les variables
dans la configuration d'exécution de l'application si nécessaire.

Le fichier `.env` est exclu du versionnement Git.

Aucune clé JWT réelle ni aucun mot de passe de développement
ne doit être publié dans le dépôt.

---

## 7. Configuration de MySQL

La base de développement MySQL est exécutée dans un conteneur Docker.

La configuration est définie dans le fichier `compose.yaml`.

| Paramètre | Valeur |
|---|---|
| Image Docker | mysql:latest |
| Conteneur | back_mysql |
| Hôte | localhost |
| Port externe | 3307 |
| Port interne | 3306 |
| Base de données | test |
| Utilisateur | user_test |
| Volume persistant | db_data |

Le port MySQL est exposé uniquement sur l'interface locale
`127.0.0.1`.

Le volume Docker permet de conserver les données entre les
redémarrages du conteneur.

Hibernate assure la création et la mise à jour du schéma
de développement avec la configuration :

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
```

### Démarrer MySQL

Démarrer Docker Desktop ou le moteur Docker.

Depuis le répertoire `back` :

```bash
docker compose up -d
```

Vérifier l'état du conteneur :

```bash
docker compose ps
```

### Arrêter MySQL

```bash
docker compose stop
```

Supprimer les conteneurs sans supprimer le volume persistant :

```bash
docker compose down
```

Attention : l'option `-v` de `docker compose down` entraîne
la suppression des volumes associés et donc des données persistées.

---

## 8. Démarrage du backend

Depuis le répertoire `back`, après configuration des variables
d'environnement :

```bash
mvn spring-boot:run
```

Spring Boot dispose également d'une intégration Docker Compose
permettant de gérer le démarrage de la base de développement.

L'API REST est accessible à l'adresse :

```text
http://localhost:8080
```

Le démarrage est confirmé par les messages suivants :

```text
Tomcat started on port 8080
Started SpringBootSecurityJwtApplication
```

L'application peut également être démarrée depuis IntelliJ IDEA
en exécutant la classe :

```text
SpringBootSecurityJwtApplication
```

Pour utiliser l'application complète, démarrer également le
frontend conformément au [README frontend](../front/README.md).

---

## 9. Initialisation des données

### Compte administrateur

Le script SQL suivant permet de créer le compte administrateur
de démonstration fourni avec le projet :

```text
src/main/resources/sql/insert_user.sql
```

Après démarrage du backend et création du schéma Hibernate,
accéder à MySQL :

```bash
docker exec -it back_mysql mysql -u user_test -p
```

Saisir le mot de passe configuré dans `DB_PASSWORD`.

Sélectionner la base :

```sql
USE test;
```

Exécuter le contenu du script `insert_user.sql` si le compte
administrateur n'existe pas encore.

Les identifiants de démonstration sont réservés à un
environnement local de développement.

Ils doivent être remplacés pour tout autre environnement.

### Enseignants

La création d'une séance nécessite un enseignant existant
dans la base de données.

Le script suivant permet d'initialiser les enseignants
de démonstration :

`src/main/resources/sql/insert_teachers.sql`

Après création du schéma Hibernate, sélectionner la base
de données et exécuter le contenu du script.

Ce script doit être exécuté une seule fois lors de
l'initialisation d'une base vierge afin d'éviter les doublons.

---

## 10. API REST

### Authentification

| Méthode | Endpoint | Accès |
|---|---|---|
| POST | /api/auth/register | Public |
| POST | /api/auth/login | Public |

### Utilisateurs

| Méthode | Endpoint | Accès |
|---|---|---|
| GET | /api/user/{id} | Propriétaire du compte |
| DELETE | /api/user/{id} | Propriétaire du compte |

### Enseignants

| Méthode | Endpoint | Accès |
|---|---|---|
| GET | /api/teacher | Utilisateur authentifié |
| GET | /api/teacher/{id} | Utilisateur authentifié |

### Séances

| Méthode | Endpoint | Accès |
|---|---|---|
| GET | /api/session | Utilisateur authentifié |
| GET | /api/session/{id} | Utilisateur authentifié |
| POST | /api/session | Administrateur |
| PUT | /api/session/{id} | Administrateur |
| DELETE | /api/session/{id} | Administrateur |
| POST | /api/session/{id}/participate/{userId} | Utilisateur concerné |
| DELETE | /api/session/{id}/participate/{userId} | Utilisateur concerné |

### Principaux codes HTTP

| Code | Signification |
|---|---|
| 200 | Requête exécutée avec succès |
| 400 | Requête invalide ou règle métier non respectée |
| 401 | Authentification absente ou invalide |
| 403 | Accès interdit |
| 404 | Ressource inexistante |
| 500 | Erreur interne inattendue |

---

## 11. Sécurité

### Authentification JWT

L'application utilise une authentification stateless basée
sur les JSON Web Tokens.

```text
Utilisateur
     |
     | Identifiants
     v
POST /api/auth/login
     |
AuthenticationManager
     |
Validation des identifiants
     |
Génération du JWT
     |
Retour du token au frontend
     |
Requêtes authentifiées
     |
Authorization: Bearer <token>
     |
Validation du JWT
     |
Chargement de l'utilisateur
     |
Contrôle des autorisations
```

Les principaux composants de sécurité sont :

| Composant | Responsabilité |
|---|---|
| WebSecurityConfig | Configuration de la sécurité HTTP |
| AuthTokenFilter | Interception et authentification des requêtes JWT |
| JwtUtils | Génération et validation des tokens |
| DatabaseUserDetailsService | Chargement des utilisateurs |
| UserDetailsImpl | Représentation de l'utilisateur authentifié |
| AuthService | Authentification et inscription |

### Mesures de sécurité

- Hachage des mots de passe avec BCrypt.
- Signature des JWT avec HS512.
- Externalisation de la clé secrète.
- Validation de la signature et de l'expiration des tokens.
- Vérification de l'existence de l'utilisateur authentifié.
- Gestion des rôles `ROLE_USER` et `ROLE_ADMIN`.
- Protection des opérations administratives.
- Contrôle de la propriété des comptes utilisateurs.
- Contrôle de l'identité lors des participations aux séances.
- Validation des données reçues par l'API.
- Absence de journalisation volontaire des tokens JWT.

---

## 12. Principales améliorations — Exercice 1

### Architecture et maintenabilité

- Respect du découpage Controller / Service / Repository.
- Suppression des accès directs aux repositories depuis les controllers.
- Déplacement des traitements métier dans les services.
- Création d'un service dédié à l'authentification et à l'inscription.
- Injection de dépendances par constructeur.
- Réduction de la duplication de code.
- Application des principes SOLID.
- Amélioration de la séparation des responsabilités.

### Gestion des exceptions

- Centralisation de la gestion des exceptions avec `@RestControllerAdvice`.
- Mise en place d'un `GlobalExceptionHandler`.
- Suppression des blocs `try/catch` redondants dans les controllers.
- Harmonisation des réponses HTTP.
- Gestion des erreurs de validation et des ressources inexistantes.

### Persistance des données

- Amélioration de la gestion des transactions.
- Suppression transactionnelle des comptes et de leurs participations.
- Préservation des participants lors de la modification d'une séance.
- Correction de la relation entre les enseignants et les séances.
- Stabilisation du port MySQL.
- Utilisation d'un volume Docker persistant.

Pour une base existante issue du starter code, le script
`sql/fix_teacher_session_relationship.sql` permet de corriger
la relation entre les enseignants et les séances si nécessaire.

### Dépendances

- Mise à jour de Spring Boot dans la branche 3.5.
- Mise à jour de JJWT, JaCoCo et Testcontainers.
- Suppression des déclarations Maven redondantes.
- Maintien de la compatibilité avec Java 21.

### Améliorations complémentaires après mentorat

- Harmonisation des annotations `@Transactional`.
- Distinction des opérations en lecture seule.
- Renommage de `UserDetailsServiceImpl` en `DatabaseUserDetailsService`.
- Application du principe d'inversion des dépendances.
- Utilisation du pattern matching avec `instanceof`.
- Renforcement de l'immutabilité de `UserDetailsImpl`.
- Utilisation de l'annotation `@Serial`.
- Suppression des redéfinitions redondantes des méthodes par défaut.
- Déplacement des conversions DTO / entités dans les services.
- Renforcement de la séparation des responsabilités des controllers.

### Validation fonctionnelle

- Compilation Maven réussie avec Java 21.
- Démarrage Spring Boot validé.
- Utilisation du débogueur IntelliJ IDEA.
- Validation de 13 scénarios fonctionnels de non-régression
  avec Postman.

---

## 13. Stratégie de tests — Exercice 2

La stratégie de tests backend repose sur plusieurs niveaux
complémentaires :

```text
             +------------------------+
             | Tests d'intégration    |
             | Spring / Testcontainers|
             +------------------------+
           +----------------------------+
           | Tests des endpoints REST   |
           | MockMvc / Mockito          |
           +----------------------------+
         +--------------------------------+
         | Tests unitaires                |
         | JUnit / Mockito                |
         +--------------------------------+
```

Les tests couvrent les comportements nominaux, les cas limites,
les erreurs métier, les erreurs de validation et les
restrictions de sécurité.

### 13.1 Organisation des tests

```text
src/test/
├── java/com/openclassrooms/starterjwt/
│   ├── configuration/
│   ├── controllers/
│   ├── exception/
│   ├── integration/
│   ├── mapper/
│   ├── security/
│   │   ├── jwt/
│   │   └── services/
│   └── services/
└── resources/
    └── application-test.yml
```

### 13.2 Tests unitaires

Les tests unitaires vérifient les comportements des classes
de manière isolée.

JUnit 5 assure l'exécution des tests et les assertions.

Mockito permet de simuler les dépendances, de contrôler
leurs comportements et de vérifier leurs interactions.

Les tests paramétrés JUnit 5 (`@ParameterizedTest`) regroupent
les scénarios similaires. Les vérifications Mockito renforcent
le contrôle des interactions attendues avec les dépendances.

Les tests suivent notamment le principe AAA :

```text
Arrange : préparer les données et les dépendances.
Act     : exécuter le comportement testé.
Assert  : vérifier le résultat obtenu.
```

Les principaux comportements testés concernent :

- L'authentification et l'inscription.
- La gestion des utilisateurs.
- La gestion des enseignants.
- La création et la modification des séances.
- La suppression des séances.
- Les inscriptions et désinscriptions.
- Les conversions entre entités et DTO.
- La génération et la validation des JWT.
- Les contrôles d'autorisation.
- La gestion des exceptions.

### 13.3 Tests des controllers

Les quatre classes de tests des controllers utilisent les Spring MVC
Test Slices (`@WebMvcTest`), avec des dépendances simulées via
`@MockitoBean` et un `ObjectMapper` injecté par Spring.
Cette approche charge un contexte web ciblé plutôt que le contexte
applicatif complet.

MockMvc permet de simuler des requêtes HTTP sans nécessiter
le démarrage d'un serveur web externe.

Les tests vérifient notamment :

- Les endpoints REST.
- Les méthodes HTTP.
- Les codes de statut.
- La validation des données.
- Les réponses JSON.
- La transmission des paramètres aux services.
- La gestion des erreurs.

### 13.4 Tests d'intégration

Les tests d'intégration fonctionnelle utilisent :

- `@SpringBootTest`.
- `@AutoConfigureMockMvc`.
- `@ActiveProfiles("test")`.
- `@DynamicPropertySource`.
- Testcontainers.
- Une véritable base MySQL.

Contrairement aux tests isolés, ces tests sollicitent
plusieurs couches réelles de l'application.

```text
MockMvc
    |
Spring Security
    |
Controllers
    |
Services / Mappers
    |
Repositories
    |
Hibernate / JPA
    |
MySQL Testcontainers
```

Ils permettent de vérifier la collaboration entre les composants,
la persistance des données et les comportements métier dans
un environnement proche de l'utilisation réelle.

---

## 14. Infrastructure de tests d'intégration

### 14.1 Testcontainers

Testcontainers démarre automatiquement une instance MySQL
dédiée à l'exécution des tests d'intégration.

| Paramètre | Valeur |
|---|---|
| Image Docker | mysql:8.4 |
| Base de données | yoga_test |
| Port externe | Attribué dynamiquement |
| Profil Spring | test |
| Cycle de vie | Temporaire |
| Base de développement | Indépendante |

Le conteneur MySQL est partagé entre les classes de tests
d'intégration au sein d'une même exécution.

La classe abstraite `AbstractIntegrationTest` centralise :

- Le démarrage du conteneur MySQL.
- La configuration dynamique de la datasource.
- L'injection des composants Spring nécessaires.
- Le nettoyage des données avant chaque test.
- Les méthodes utilitaires de création des données de test.
- L'authentification des utilisateurs de test.

Les données sont réinitialisées entre les scénarios afin
de limiter les dépendances entre les tests.

### 14.2 Profil Spring de test

La configuration dédiée est disponible dans :

```text
src/test/resources/application-test.yml
```

Elle permet notamment :

- De désactiver l'intégration Docker Compose de développement.
- D'utiliser les paramètres MySQL fournis par Testcontainers.
- De créer et supprimer automatiquement le schéma de test.
- De désactiver l'initialisation SQL automatique.
- D'utiliser une clé JWT réservée aux tests.
- D'adapter les niveaux de journalisation.

La configuration `AppConfig` de développement est désactivée
lorsque le profil `test` est actif.

La base de développement et son fichier `.env` ne sont pas
nécessaires pour exécuter les tests d'intégration.

Attention : le profil `test` est destiné à être utilisé par
l'infrastructure de tests. Il ne doit pas être utilisé pour
démarrer manuellement l'application sur une base de développement.

### 14.3 Suites de tests d'intégration

| Classe | Périmètre |
|---|---|
| InfrastructureIntegrationTest | Contexte Spring, connexion MySQL et isolation |
| AuthIntegrationTest | Inscription, authentification et sécurité |
| TeacherIntegrationTest | Consultation des enseignants |
| UserIntegrationTest | Consultation, propriété et suppression des comptes |
| SessionIntegrationTest | CRUD, validation, participations et autorisations |

Les tests d'intégration vérifient notamment les données
effectivement persistées en base et les restrictions d'accès
appliquées par Spring Security.

---

## 15. Exécution des tests

### 15.1 Prérequis

Docker doit être démarré pour permettre l'exécution
des tests d'intégration.

Vérifier son fonctionnement :

```bash
docker version
docker ps
```

Il n'est pas nécessaire de démarrer manuellement le backend
ou la base MySQL de développement.

Testcontainers gère automatiquement l'infrastructure nécessaire.

La première exécution peut être plus longue en raison du
téléchargement des images Docker et des dépendances Maven.

### 15.2 Exécuter tous les tests

Depuis le répertoire `back` :

```bash
mvn clean test
```

### 15.3 Exécuter une classe de tests unitaires

```powershell
mvn "-Dtest=SessionServiceTest" test
```

### 15.4 Exécuter une classe de tests d'intégration

```powershell
mvn "-Dtest=SessionIntegrationTest" test
```

### 15.5 Exécuter uniquement les suites d'intégration

```powershell
mvn "-Dtest=*IntegrationTest" test
```

### 15.6 Validation complète

```bash
mvn clean verify
```

Cette commande permet :

1. De nettoyer les anciens fichiers de compilation.
2. De compiler le code source.
3. De compiler les tests.
4. D'exécuter les tests automatisés.
5. De générer les rapports de couverture.
6. De construire le package de l'application.
7. De vérifier les seuils de couverture JaCoCo.

La validation est réussie lorsque Maven affiche :

```text
All coverage checks have been met.
BUILD SUCCESS
```

---

## 16. Résultats des tests automatisés

### 16.1 Bilan général

| Indicateur | Résultat |
|---|---:|
| Suites de tests | 22 |
| Tests exécutés | 375 |
| Tests réussis | 375 |
| Échecs | 0 |
| Erreurs | 0 |
| Tests ignorés | 0 |
| Taux de réussite | 100 % |

### 16.2 Répartition des tests

| Catégorie | Nombre |
|---|---:|
| Tests hors package integration | 244 |
| Tests d'intégration fonctionnelle | 128 |
| Tests d'intégration infrastructure | 3 |
| Total | 375 |

Le package `integration` contient 131 tests.

```text
131 / 375 x 100 = 34,93 %
```

Le seuil minimal de 30 % de tests d'intégration demandé
par OpenClassrooms est respecté.

Même en excluant les trois tests d'infrastructure,
les 128 tests d'intégration fonctionnelle représentent
34,13 % de l'ensemble des tests backend.

Les deux tests de contexte Spring présents dans `AppConfigTest`
ne sont pas comptabilisés dans ce ratio conservateur.

---

## 17. Couverture du code — JaCoCo

### 17.1 Configuration Maven

JaCoCo est intégré au cycle de vie Maven.

| Objectif JaCoCo | Responsabilité |
|---|---|
| prepare-agent | Instrumentation du code Java |
| report | Génération des rapports de couverture |
| check | Vérification des seuils de couverture |

Les seuils sont configurés à 80 % pour les six indicateurs :

- Instructions.
- Branches.
- Lignes.
- Méthodes.
- Complexité.
- Classes.

La vérification est exécutée pendant la phase Maven `verify`.

### 17.2 Résultats définitifs

| Indicateur | Éléments couverts | Couverture | Seuil |
|---|---:|---:|---:|
| Instructions | 1512 / 1512 | 100 % | 80 % |
| Branches | 76 / 76 | 100 % | 80 % |
| Lignes | 443 / 443 | 100 % | 80 % |
| Méthodes | 106 / 106 | 100 % | 80 % |
| Complexité | 144 / 144 | 100 % | 80 % |
| Classes | 22 / 22 | 100 % | 80 % |

Tous les seuils de couverture sont validés.

Les 375 tests backend permettent d'atteindre une
couverture de 100 % sur les six indicateurs JaCoCo,
dans le périmètre de couverture défini.

### 17.3 Périmètre de couverture

Le package `dto` est exclu de la couverture JaCoCo,
conformément aux consignes pédagogiques du projet.

Le code généré automatiquement par Lombok est également
filtré afin de concentrer la mesure sur le code écrit
et maintenu manuellement.

Cette configuration est définie dans :

```text
back/lombok.config
```

```properties
config.stopBubbling = true
lombok.addLombokGeneratedAnnotation = true
```

L'annotation `@lombok.Generated` permet à JaCoCo d'identifier
et de filtrer les éléments générés automatiquement.

Ce filtrage ne modifie pas le nombre de tests exécutés.

Les comportements métier et les méthodes écrites manuellement
restent inclus dans le périmètre analysé.

### 17.4 Couverture du point d'entrée de l'application

La méthode `main()` de la classe
`SpringBootSecurityJwtApplication` constitue le point
d'entrée de l'application Spring Boot.

La classe abstraite `AbstractIntegrationTest` utilise
la configuration suivante :

```java
@SpringBootTest(useMainMethod = SpringBootTest.UseMainMethod.ALWAYS)
@AutoConfigureMockMvc
@ActiveProfiles("test")
```

Cette configuration permet d'exécuter la méthode `main()`
lors du démarrage du contexte Spring utilisé par les
tests d'intégration.

Elle permet ainsi de couvrir le point d'entrée réel
de l'application sans ajouter de test supplémentaire
uniquement destiné à augmenter la couverture.

Le profil `test` et la configuration dynamique de
Testcontainers permettent de conserver un environnement
de test isolé de la base de données de développement.

Aucun élément du périmètre analysé par JaCoCo
ne reste non couvert.

Une couverture de 100 % ne garantit toutefois pas
à elle seule l'absence d'anomalies.

### 17.5 Rapports de couverture

Rapport HTML :

```text
target/site/jacoco/index.html
```

Rapport XML :

```text
target/site/jacoco/jacoco.xml
```

Rapports Maven Surefire :

```text
target/surefire-reports/
```

Les rapports sont générés localement dans `target/`, qui n’est pas
versionné. Une copie du rapport HTML est destinée à la publication
dans `reports/coverage/backend-jacoco/` à la racine du dépôt.

Sous Windows PowerShell, ouvrir le rapport HTML :

```powershell
Invoke-Item target/site/jacoco/index.html
```

---

## 18. Compilation et packaging

Compiler le projet :

```bash
mvn clean compile
```

Construire le package de l'application :

```bash
mvn clean package
```

Exécuter la validation complète avec les seuils JaCoCo :

```bash
mvn clean verify
```

Le fichier JAR exécutable est généré dans :

```text
target/yoga-app-0.0.1-SNAPSHOT.jar
```

---

## 19. Tests manuels avec Postman

La collection Postman est disponible dans :

```text
postman/yoga.postman_collection.json
```

Elle permet de vérifier les principaux endpoints de l'API REST.

Pour utiliser la collection :

1. Démarrer MySQL.
2. Démarrer le backend Spring Boot.
3. Importer la collection dans Postman.
4. Exécuter les requêtes d'authentification.
5. Utiliser les JWT retournés pour les requêtes protégées.

Les tokens doivent être conservés dans des variables Postman
locales et ne doivent pas être codés en dur dans la collection.

Les tests manuels complètent les tests automatisés,
notamment pour l'exploration de l'API et le débogage.

---

## 20. Points de vigilance et améliorations futures

### Reproductibilité

L'image MySQL de développement utilise le tag `latest`.

L'utilisation d'une version figée permettrait d'améliorer
la reproductibilité des installations.

### Tests

Les tests d'intégration utilisent MySQL 8.4 et ne nécessitent
pas la base de développement.

Les tests de charge, de concurrence et de performance ne
font pas partie du périmètre actuel.

### Journalisation

Les quatre controllers REST utilisent SLF4J via `@Slf4j`.
Les demandes de consultation et d’authentification sont journalisées
au niveau DEBUG, et les demandes de création, modification ou
suppression administrative au niveau INFO, ainsi que la suppression
de compte. Les messages ajoutés ne contiennent ni identifiants,
ni mots de passe, ni tokens JWT. Ils signalent la réception des
requêtes, et non leur réussite.

Certains tests négatifs génèrent volontairement des messages
d'avertissement liés à des JWT invalides ou expirés.

Ces messages sont attendus dans les scénarios correspondants.

### Configuration Hibernate

Des avertissements non bloquants peuvent apparaître lors
de l'initialisation du schéma temporaire de test avec
`ddl-auto: create-drop`.

### Sécurité

Les identifiants de démonstration et les paramètres Docker
locaux sont destinés à un environnement de développement.

Une configuration spécifique serait nécessaire pour un
déploiement en production.

### Intégration continue

Un pipeline CI pourrait automatiser :

- La compilation Maven.
- L'exécution des tests.
- Le démarrage des conteneurs de test.
- La vérification des seuils JaCoCo.
- La publication des rapports.
- L'analyse statique et la surveillance des dépendances.

---

## 21. Documentation complémentaire

- [Documentation principale](../README.md)
- [Documentation frontend Angular](../front/README.md)

---

## 22. Auteur

**Carole Perrier**

Formation Lead Developer Java Angular — OpenClassrooms

Projet 4 — Testez et améliorez une application full-stack

- Exercice 1 : Améliorez le code existant.
- Exercice 2 : Implémentez les tests automatisés.

---

**375 tests backend réussis.**

**34,93 % de tests d'intégration.**

**100 % de couverture sur les six indicateurs JaCoCo.**

**Tous les seuils JaCoCo validés — BUILD SUCCESS.**
