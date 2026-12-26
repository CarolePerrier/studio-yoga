# 🧘 Studio Yoga — Full-Stack Application

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.16-green)
![Angular](https://img.shields.io/badge/Angular-19-red)
![TypeScript](https://img.shields.io/badge/TypeScript-5.8-blue)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue)
![Docker](https://img.shields.io/badge/Docker-Containerization-blue)
![Tests](https://img.shields.io/badge/Tests-673_passed-brightgreen)
![Jest](https://img.shields.io/badge/Jest-100%25-brightgreen)
![Cypress](https://img.shields.io/badge/Cypress-coverage_%3E_88%25-brightgreen)
![JaCoCo](https://img.shields.io/badge/JaCoCo-coverage_%3E_99%25-brightgreen)

## 📖 Présentation

Studio Yoga est une application web full-stack permettant de gérer
des séances de yoga, des comptes utilisateurs, des professeurs et
les inscriptions aux séances.

Ce projet a été réalisé dans le cadre du parcours
**Lead Developer Java Angular — OpenClassrooms**.

- **Projet 4 :** Testez et améliorez une application full-stack
- **Auteur :** Carole Perrier
- **Frontend :** Angular / TypeScript
- **Backend :** Java / Spring Boot
- **Base de données :** MySQL

Le projet repose sur une application existante ayant fait l'objet
d'une analyse, d'une refactorisation, d'une sécurisation et de la
mise en place d'une stratégie complète de tests automatisés.

---

## 🎯 Objectifs du projet

- Analyser et améliorer une application full-stack existante.
- Identifier et corriger les anomalies fonctionnelles.
- Améliorer la qualité, la lisibilité et la maintenabilité du code.
- Appliquer les principes MVC, SOLID et Clean Code.
- Renforcer la sécurité de l'application.
- Mettre en place des tests unitaires, d'intégration et end-to-end.
- Mesurer et améliorer la couverture du code.
- Documenter l'installation, l'utilisation et les tests.

---

## ✨ Fonctionnalités

### Utilisateur

- Création d'un compte.
- Authentification sécurisée.
- Consultation des séances de yoga.
- Consultation des détails d'une séance.
- Inscription à une séance.
- Désinscription d'une séance.
- Consultation des informations personnelles.
- Suppression de son propre compte.

### Administrateur

- Consultation des séances.
- Création d'une séance.
- Modification d'une séance.
- Suppression d'une séance.
- Sélection d'un professeur associé à une séance.

### Sécurité

- Authentification par JWT.
- Hachage des mots de passe avec BCrypt.
- Contrôle des accès selon les rôles.
- Vérification de l'identité des utilisateurs.
- Protection des routes frontend et des endpoints backend.
- Validation des données reçues par l'API REST.
- Gestion centralisée des exceptions.

---

## 🏗️ Architecture générale

```text
                  UTILISATEUR
                       |
                       v
            +---------------------+
            |  FRONTEND ANGULAR   |
            |                     |
            | Components          |
            | Services            |
            | Guards              |
            | JWT Interceptor     |
            +----------+----------+
                       |
                       | HTTP / JSON / JWT
                       v
            +---------------------+
            |   API REST JAVA     |
            |    SPRING BOOT      |
            |                     |
            | Spring Security     |
            | Controllers         |
            | Services            |
            | Mappers / DTO       |
            | Repositories        |
            +----------+----------+
                       |
                       | JPA / Hibernate
                       v
            +---------------------+
            |       MySQL         |
            |       Docker        |
            +---------------------+
```

L'application repose sur une séparation des responsabilités
entre le frontend, le backend et la couche de persistance.

Le frontend communique avec le backend au moyen d'une API REST
sécurisée par JWT.

Le backend utilise une architecture en couches afin de séparer
la gestion des requêtes HTTP, les traitements métier,
la conversion des données et l'accès à la base de données.

---

## 🛠️ Stack technique

### Frontend

| Technologie | Version | Rôle |
|---|---|---|
| Angular | 19.2.25 | Framework frontend |
| Angular CLI | 19.2.27 | Outils de développement Angular |
| Angular Material | 19.2.x | Composants d'interface |
| TypeScript | 5.8.3 | Langage de développement |
| RxJS | 7.8.x | Programmation réactive |
| HTML / CSS | — | Structure et présentation |
| Jest | 29.7.0 | Tests unitaires et d'intégration |
| Cypress | 15.21.2 | Tests end-to-end |
| Istanbul / NYC | 17.1.x pour NYC | Couverture E2E |
| ESLint | 9.39.5 | Analyse statique du code |

### Backend

| Technologie | Version | Rôle |
|---|---|---|
| Java | 21 | Langage de développement |
| Spring Boot | 3.5.16 | Framework backend |
| Spring MVC | — | API REST |
| Spring Security | — | Authentification et autorisation |
| Spring Data JPA | — | Accès aux données |
| Hibernate | — | Mapping objet-relationnel |
| MySQL | latest / 8.4 pour les tests | Base de données |
| Maven | 3.9.x | Gestion du build et des dépendances |
| MapStruct | 1.6.3 | Conversion des entités et DTO |
| Lombok | 1.18.32 | Génération de code |
| JJWT | 0.13.0 | Gestion des tokens JWT |
| JUnit 5 | — | Tests automatisés |
| Mockito | — | Simulation des dépendances |
| MockMvc | — | Tests des endpoints REST |
| Testcontainers | 1.21.4 | Tests d'intégration avec MySQL |
| JaCoCo | 0.8.13 | Mesure de la couverture Java |

### Environnement et outils

- Git / GitHub
- Docker / Docker Compose
- IntelliJ IDEA
- Visual Studio Code
- Postman
- Node.js 22
- npm 10

---

## 📁 Structure du projet

```text
studio-yoga/
├── README.md
├── .gitignore
│
├── back/
│   ├── README.md
│   ├── pom.xml
│   ├── lombok.config
│   ├── compose.yaml
│   ├── .env.example
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   └── resources/
│       └── test/
│           ├── java/
│           └── resources/
│
└── front/
    ├── README.md
    ├── package.json
    ├── package-lock.json
    ├── angular.json
    ├── jest.config.js
    ├── setup-jest.ts
    ├── cypress.config.ts
    ├── proxy.conf.json
    ├── cypress/
    └── src/
```

---

## 🚀 Installation et démarrage

### 1. Prérequis

Les outils suivants doivent être installés :

- Java JDK 21
- Maven 3.9.x
- Node.js 22
- npm 10.x
- Git
- Docker avec Docker Compose

Vérification des installations :

```bash
java -version
mvn -version
node -v
npm -v
git --version
docker --version
docker compose version
```

### 2. Cloner le projet

```bash
git clone https://github.com/CarolePerrier/studio-yoga.git
cd studio-yoga
```

### 3. Configurer le backend

Depuis la racine du projet :

```powershell
cd back
Copy-Item .env.example .env
```

Sous Linux ou macOS :

```bash
cd back
cp .env.example .env
```

Configurer ensuite le fichier `.env` avec des valeurs locales.

```dotenv
TOKEN_SECRET=CHANGE_ME
DB_USER=user_test
DB_PASSWORD=CHANGE_ME
DB_HOST=localhost
DB_PORT=3307
DB_NAME=test
```

Les valeurs `CHANGE_ME` doivent être remplacées avant le démarrage.

La clé JWT doit être générée aléatoirement, encodée en Base64
et contenir au minimum 512 bits avant encodage, conformément
à l'utilisation de l'algorithme HS512.

Le fichier `.env` contient des informations sensibles et ne doit
jamais être publié dans le dépôt Git.

### 4. Démarrer MySQL

Démarrer Docker Desktop ou le moteur Docker.

Depuis le répertoire `back` :

```bash
docker compose up -d
```

Vérifier le démarrage du conteneur :

```bash
docker compose ps
```

Configuration MySQL de développement :

| Paramètre | Valeur |
|---|---|
| Conteneur | back_mysql |
| Hôte | localhost |
| Port externe | 3307 |
| Port interne | 3306 |
| Base de données | test |

Consulter le [README backend](back/README.md) pour les informations
complémentaires relatives à la configuration et aux données
nécessaires à l'utilisation de l'application.

### 5. Démarrer le backend

Depuis le répertoire `back` :

```bash
mvn spring-boot:run
```

L'API REST est accessible à l'adresse :

```text
http://localhost:8080
```

### 6. Démarrer le frontend

Dans un second terminal, depuis la racine du projet :

```bash
cd front
npm ci
npm start
```

L'application est accessible à l'adresse :

```text
http://localhost:4200
```

Le proxy Angular redirige les requêtes `/api` vers le backend
Spring Boot sur le port 8080.

---

## 🧪 Stratégie de tests automatisés

La stratégie de tests repose sur trois niveaux complémentaires.

### Tests unitaires

Ils vérifient le comportement d'un composant ou d'une classe
de manière isolée.

Les dépendances peuvent être simulées afin de contrôler
les données et les comportements utilisés pendant le test.

Outils principaux :

- Jest
- JUnit
- Mockito

### Tests d'intégration

Ils vérifient la collaboration entre plusieurs composants
de l'application.

Côté backend, les tests fonctionnels sollicitent notamment :

```text
MockMvc
    |
Spring Security / JWT
    |
Controllers
    |
Services / Mappers
    |
Repositories
    |
JPA / Hibernate
    |
MySQL / Testcontainers
```

Une véritable base MySQL dédiée aux tests est démarrée
automatiquement avec Testcontainers.

Cette base est indépendante de la base de développement.

### Tests end-to-end

Les tests Cypress vérifient les parcours utilisateurs
depuis le navigateur.

Ils couvrent notamment :

- L'inscription et l'authentification.
- La navigation.
- La gestion du compte utilisateur.
- La consultation des séances.
- La création et la modification des séances.
- La suppression des séances.
- Les inscriptions et désinscriptions.
- Les restrictions d'accès.

Les réponses de l'API sont simulées avec Cypress afin
d'obtenir des scénarios déterministes et indépendants
de l'état de la base de données.

Ces tests E2E couvrent les parcours frontend, mais ne constituent
pas des tests end-to-end de l'ensemble de la chaîne full-stack
avec un backend réel.

---

## ▶️ Exécuter les tests

### Frontend — Jest

Depuis le répertoire `front` :

```bash
npm ci
npm test
```

Exécution avec génération du rapport de couverture :

```bash
npm run test:coverage
```

Mode interactif :

```bash
npm run test:watch
```

Rapport HTML :

```text
front/coverage/jest/index.html
```

### Frontend — Cypress

Depuis le répertoire `front` :

```bash
npm run e2e
```

Exécution automatisée en mode headless :

```bash
npm run e2e:ci
```

Génération du rapport de couverture :

```bash
npm run e2e:coverage
```

Rapport HTML :

```text
front/coverage/lcov-report/index.html
```

Les tests Cypress utilisent une API simulée.
Le démarrage du backend et de MySQL n'est donc pas nécessaire
pour exécuter ces scénarios.

### Backend — JUnit, Mockito et Testcontainers

Docker doit être démarré pour permettre l'exécution
des tests d'intégration MySQL.

Depuis le répertoire `back` :

```bash
mvn clean test
```

Exécution d'une classe de tests spécifique :

```bash
mvn -Dtest=SessionIntegrationTest test
```

Validation complète du build, des tests et des seuils
de couverture JaCoCo :

```bash
mvn clean verify
```

Rapport HTML :

```text
back/target/site/jacoco/index.html
```

Rapport XML :

```text
back/target/site/jacoco/jacoco.xml
```

Rapports d'exécution Maven Surefire :

```text
back/target/surefire-reports/
```

La commande `mvn clean verify` vérifie automatiquement
les six seuils de couverture JaCoCo configurés à 80 %.

---

## 📊 Résultats des tests automatisés

### Bilan global

| Technologie | Tests exécutés | Réussis | Échecs |
|---|---:|---:|---:|
| Jest | 186 | 186 | 0 |
| Cypress | 114 | 114 | 0 |
| JUnit / Mockito / Testcontainers | 373 | 373 | 0 |
| **TOTAL** | **673** | **673** | **0** |

### Couverture du code

| Indicateur | Jest | Cypress | JaCoCo |
|---|---:|---:|---:|
| Instructions | 100 % | 92,57 % | 100 % |
| Branches | 100 % | 88,63 % | 100 % |
| Fonctions / Méthodes | 100 % | 93,33 % | 100 % |
| Lignes | 100 % | 92,01 % | 100 % |
| Complexité | — | — | 100 % |
| Classes | — | — | 100 % |

Tous les indicateurs mesurés dépassent le seuil
de couverture de 80 % demandé par OpenClassrooms.

Le frontend atteint 100 % de couverture avec Jest
et le backend atteint 100 % de couverture sur les
six indicateurs JaCoCo.

### Proportion des tests d'intégration

| Périmètre | Tests d'intégration | Total | Proportion |
|---|---:|---:|---:|
| Frontend Jest | 60 minimum | 186 | 32,26 % minimum |
| Backend | 131 | 373 | 35,12 % |

Le seuil minimal de 30 % de tests d'intégration est respecté
pour le frontend et le backend.

Le backend comporte 128 tests d'intégration fonctionnelle
et 3 tests d'intégration d'infrastructure dans le package
`integration`.

Même en ne comptabilisant que les tests fonctionnels,
la proportion atteint 34,32 %.

### Périmètre de couverture

Les résultats doivent être interprétés en fonction
du périmètre analysé par chaque outil.

- Jest mesure la couverture du code TypeScript applicatif
  inclus dans sa configuration.
- Cypress mesure la couverture du frontend instrumenté
  pendant les parcours utilisateurs.
- JaCoCo exclut le package `dto`, conformément aux
  consignes du projet.
- Le code automatiquement généré par Lombok est identifié
  avec l'annotation `@lombok.Generated` et filtré par JaCoCo.
- Les méthodes écrites manuellement restent incluses
  dans le périmètre de couverture JaCoCo.
- La méthode `main()` de l'application Spring Boot est
  exécutée lors du démarrage du contexte Spring dans
  les tests d'intégration, grâce à la configuration
  `@SpringBootTest(useMainMethod = SpringBootTest.UseMainMethod.ALWAYS)`.

Le filtrage du code généré par Lombok affine le périmètre
de mesure sans augmenter artificiellement le nombre
de tests exécutés.

Une couverture élevée constitue un indicateur de qualité,
mais ne garantit pas à elle seule l'absence d'anomalies.

---

## 🔍 Qualité et maintenabilité

### Frontend

- Organisation du code par responsabilités.
- Amélioration de la navigation.
- Renforcement de la validation des formulaires.
- Gestion des routes protégées.
- Gestion de l'authentification avec JWT.
- Tests automatisés des composants et services.
- Analyse statique avec ESLint.

Vérification ESLint :

```bash
npm run lint
```

Compilation Angular :

```bash
npm run build
```

### Backend

- Architecture en couches.
- Injection de dépendances par constructeur.
- Séparation des responsabilités.
- Utilisation de DTO et de MapStruct.
- Conversion des données dans les services.
- Gestion centralisée des exceptions.
- Gestion transactionnelle des traitements métier.
- Validation des données avec Jakarta Bean Validation.
- Renforcement des contrôles d'accès.
- Optimisation de la validation des tokens JWT.
- Tests unitaires et d'intégration.
- Vérification automatique des seuils JaCoCo.

---

## ⚠️ Limites et pistes d'amélioration

- Les scénarios Cypress reposent sur une API simulée.
  Des tests full-stack avec un backend réel pourraient
  compléter la stratégie existante.
- L'image MySQL de développement utilise le tag `latest`.
  Une version figée améliorerait la reproductibilité.
- Des avertissements liés aux dépendances npm et à la taille
  du bundle Angular restent à surveiller.
- Les scénarios de charge et de concurrence ne sont pas
  couverts par la stratégie de tests actuelle.
- Une intégration continue pourrait automatiser l'ensemble
  des vérifications frontend et backend.

Ces pistes ne remettent pas en cause les résultats
des tests automatisés présentés dans ce document.

---

## 📚 Documentation complémentaire

- [Documentation frontend Angular](front/README.md)
- [Documentation backend Java / Spring Boot](back/README.md)

Ces documents détaillent l'architecture, la configuration,
les commandes de développement, la stratégie de tests
et les rapports de couverture propres à chaque partie.

---

## 🌿 Gestion des versions

| Branche | Description |
|---|---|
| main | Branche principale |
| refactor/frontend | Refactorisation frontend |
| refactor/backend | Refactorisation backend |
| refactor/fullstack | Consolidation des améliorations full-stack |
| feature/automated-tests | Implémentation des tests automatisés |

Les branches de développement permettent de conserver
l'historique des différentes étapes du projet.

---

## 👩‍💻 Auteur

**Carole Perrier**

Parcours Lead Developer Java Angular — OpenClassrooms

Projet 4 — Testez et améliorez une application full-stack

GitHub : https://github.com/CarolePerrier

### Projet d'origine

https://github.com/OpenClassrooms-Student-Center/Testez-et-am-liorez-une-application-full-stack

---

**Studio Yoga — Java · Spring Boot · Angular · MySQL · Docker**

**673 tests automatisés réussis — Tous les seuils de couverture validés.**
