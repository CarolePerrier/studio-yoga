# Studio Yoga — Backend Java / Spring Boot

## Présentation du projet

Studio Yoga est une application web full-stack de gestion et de réservation de séances de yoga, réalisée dans le cadre du projet 4 de la formation Lead Developer Java Angular d'OpenClassrooms : **Testez et améliorez une application full-stack**.

L'application permet :

- L'inscription et l'authentification des utilisateurs.
- La consultation des séances de yoga.
- L'inscription et la désinscription aux séances.
- La consultation et la suppression de son compte utilisateur.
- La création, la modification et la suppression des séances par les administrateurs.

Ce dépôt reprend le starter code fourni par OpenClassrooms et intègre des améliorations relatives à la maintenabilité, à l'architecture, à la sécurité et à la qualité logicielle.

## Stack technique

| Technologie | Version |
|---|---|
| Java — JDK Eclipse Adoptium | 21.0.13 |
| Spring Boot | 3.5.16 |
| Spring Security | 6.5.x |
| Spring Data JPA | 3.5.x |
| Hibernate | 6.6.x |
| JJWT | 0.13.0 |
| MapStruct | 1.6.3 |
| Maven | 3.9.16 |
| MySQL | Image Docker mysql:latest |
| Docker Desktop | 4.102.0 |
| Docker Engine | 29.10.1 |
| Docker Compose | 5.8.1 |
| JaCoCo | 0.8.13 |
| Testcontainers | 1.21.4 |

Les versions exactes des dépendances Java sont définies ou gérées dans le fichier `pom.xml`.

## Architecture de l'application

L'application respecte une architecture en couches permettant de séparer les responsabilités :

```text
Frontend Angular
       |
       | HTTP / JSON / JWT
       v
Controllers
       |
       v
Services
       |
       v
Repositories
       |
       v
MySQL
```

Organisation des principaux packages Java :

| Package | Responsabilité |
|---|---|
| controllers | Exposition des endpoints de l'API REST |
| services | Traitements et règles métier |
| repository | Accès aux données |
| models | Entités JPA |
| dto | Objets de transfert de données |
| mapper | Conversion entre entités et DTO |
| exception | Exceptions métier et gestion centralisée des erreurs |
| payload | Objets de requête et de réponse |
| security | Authentification, autorisation et gestion des JWT |

## Prérequis

- JDK 21.
- Maven 3.9.3 ou supérieur.
- Docker Desktop.
- Docker Compose.
- Git.
- IntelliJ IDEA ou un autre environnement de développement Java.
- Postman pour les tests de l'API REST.

## Installation

Cloner le dépôt GitHub :

```bash
git clone -b refactor/fullstack https://github.com/CarolePerrier/studio-yoga.git
cd studio-yoga/back
```

## Configuration des variables d'environnement

Créer un fichier `.env` à partir du fichier `.env.example`.

Sous Windows PowerShell :

```powershell
Copy-Item .env.example .env
```

Renseigner les variables suivantes :

| Variable | Description |
|---|---|
| TOKEN_SECRET | Clé secrète JWT encodée en Base64 |
| DB_USER | Utilisateur MySQL |
| DB_PASSWORD | Mot de passe MySQL |
| DB_HOST | Hôte MySQL : localhost |
| DB_PORT | Port MySQL : 3307 |
| DB_NAME | Nom de la base de données : test |

La clé JWT doit contenir au minimum 64 octets après décodage Base64 pour être compatible avec l'algorithme HS512.

Exemple de génération d'une clé sous PowerShell :

```powershell
$bytes = New-Object byte[] 64
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Reporter la clé générée dans la variable `TOKEN_SECRET` du fichier `.env`.

Le fichier `.env` est exclu du versionnement Git afin de ne pas exposer les informations sensibles.

Pour un démarrage depuis PowerShell, charger les variables dans l'environnement du processus :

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

Pour un démarrage depuis IntelliJ IDEA, configurer les mêmes variables dans la configuration d'exécution de l'application.

## Configuration de la base de données

La base de données MySQL est exécutée dans un conteneur Docker.

| Paramètre | Valeur |
|---|---|
| Conteneur | back_mysql |
| Hôte | localhost |
| Port externe | 3307 |
| Port interne | 3306 |
| Base de données | test |
| Volume persistant | db_data |

Le port MySQL est exposé uniquement sur l'interface locale `127.0.0.1`.

Le volume Docker permet de conserver les données entre les redémarrages du conteneur.

Hibernate assure la création et la mise à jour du schéma de développement grâce à la configuration `ddl-auto: update`.

## Démarrage du backend

Démarrer Docker Desktop et vérifier que le moteur Docker est opérationnel :

```bash
docker version
docker ps
```

Depuis le répertoire `back`, après avoir configuré les variables d'environnement, exécuter :

```bash
mvn spring-boot:run
```

Spring Boot utilise son intégration Docker Compose pour démarrer la base de données MySQL.

Le backend est accessible à l'adresse :

```text
http://localhost:8080
```

Le démarrage est confirmé par les messages suivants :

```text
Tomcat started on port 8080
Started SpringBootSecurityJwtApplication
```

L'application peut également être démarrée depuis IntelliJ IDEA en exécutant la classe `SpringBootSecurityJwtApplication`.

## Initialisation du compte administrateur

Lors de la première installation, le script SQL suivant permet de créer le compte administrateur de démonstration :

```text
src/main/resources/sql/insert_user.sql
```

Pour accéder à MySQL :

```bash
docker exec -it back_mysql mysql -u user_test -p
```

Saisir le mot de passe configuré dans `DB_PASSWORD`, puis sélectionner la base :

```sql
USE test;
```

Exécuter le contenu du script `insert_user.sql` si le compte administrateur n'existe pas encore.

Les identifiants de démonstration fournis dans le starter code sont réservés à un environnement local de développement. Ils doivent être remplacés pour tout autre environnement.

## Principales améliorations — Exercice 1

### Architecture et maintenabilité

- Respect du découpage Controller → Service → Repository.
- Suppression des accès directs aux repositories depuis les controllers.
- Déplacement des traitements métier dans les services.
- Création d'un service dédié à l'authentification et à l'inscription.
- Utilisation de l'injection de dépendances par constructeur.
- Réduction de la duplication de code.
- Amélioration de la séparation des responsabilités.
- Application des principes SOLID.

### Gestion des exceptions

- Centralisation de la gestion des exceptions avec `@RestControllerAdvice`.
- Mise en place d'un `GlobalExceptionHandler`.
- Suppression des blocs `try/catch` redondants dans les controllers.
- Harmonisation des réponses HTTP.
- Gestion des erreurs de validation, des paramètres invalides et des ressources inexistantes.

### Sécurité

- Externalisation des informations sensibles dans des variables d'environnement.
- Authentification stateless par JWT.
- Utilisation de BCrypt pour le hachage des mots de passe.
- Gestion des rôles utilisateur et administrateur.
- Protection des opérations réservées aux administrateurs.
- Contrôle des droits d'accès aux comptes utilisateurs.
- Contrôle des inscriptions et désinscriptions aux séances.
- Suppression des JWT codés en dur dans les requêtes Postman.

### Persistance des données

- Amélioration de la gestion des transactions.
- Suppression transactionnelle des comptes utilisateurs et de leurs participations.
- Préservation des participants lors de la modification d'une séance.
- Correction de la relation entre les enseignants et les séances.
- Stabilisation du port MySQL.
- Utilisation d'un volume Docker persistant.

Pour une base existante issue du starter code, le script `sql/fix_teacher_session_relationship.sql` permet de corriger la relation entre les enseignants et les séances si nécessaire.

### Dépendances

- Mise à jour de Spring Boot dans la branche 3.5.
- Mise à jour de JJWT, JaCoCo et Testcontainers.
- Suppression des déclarations Maven redondantes.
- Maintien de la compatibilité avec Java 21.

### Améliorations complémentaires — v1.0.1

À la suite de la session de mentorat, plusieurs améliorations complémentaires ont été apportées au backend :

- Harmonisation des annotations `@Transactional` au niveau des classes de service, avec distinction explicite des opérations en lecture seule.
- Renommage de `UserDetailsServiceImpl` en `DatabaseUserDetailsService` afin de clarifier sa responsabilité.
- Application du principe d'inversion des dépendances (D de SOLID) dans les composants de sécurité.
- Utilisation du pattern matching avec `instanceof`, compatible avec Java 21.
- Renforcement de l'immutabilité des attributs de `UserDetailsImpl` avec le mot-clé `final`.
- Utilisation de l'annotation `@Serial`.
- Suppression des redéfinitions redondantes des méthodes par défaut de l'interface `UserDetails`.

### Validation technique et fonctionnelle

- Compilation Maven réussie avec Java 21.
- Démarrage de l'application Spring Boot validé.
- Utilisation du débogueur IntelliJ IDEA : points d'arrêt, inspection des variables, pile d'appels et exécution pas à pas.
- Validation de 13 scénarios fonctionnels de non-régression avec Postman, couvrant notamment l'authentification, la gestion des comptes, la gestion des sessions et les participations.

Les tests automatisés et la mesure de couverture du code seront développés dans le cadre de l'exercice 2.

## Compilation et vérifications

Compiler le projet et exécuter le cycle Maven de test :

```bash
mvn clean test
```

Générer le package de l'application :

```bash
mvn clean package
```

À la clôture de l'exercice 1, la compilation Maven est réussie.

La création et l'enrichissement des tests automatisés Java ainsi que la mesure de leur couverture sont prévus dans l'exercice 2.

## Tests de l'API REST avec Postman

La collection Postman est disponible dans :

```text
postman/yoga.postman_collection.json
```
