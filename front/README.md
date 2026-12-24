# Studio Yoga — Frontend Angular

![Angular](https://img.shields.io/badge/Angular-19.2.25-red)
![TypeScript](https://img.shields.io/badge/TypeScript-5.8.3-blue)
![Node.js](https://img.shields.io/badge/Node.js-22-green)
![ESLint](https://img.shields.io/badge/ESLint-9.39.5-purple)
![Jest](https://img.shields.io/badge/Jest-29.7.0-green)
![Cypress](https://img.shields.io/badge/Cypress-15.21.2-green)
![Jest Coverage](https://img.shields.io/badge/Jest_Coverage-100%25-brightgreen)
![Cypress Coverage](https://img.shields.io/badge/Cypress_Coverage-92.57%25-brightgreen)
![Tests](https://img.shields.io/badge/Tests-300_passed-brightgreen)

[Retour à la documentation principale](../README.md)

---

## 1. Présentation du projet

Studio Yoga est une application web full-stack de gestion et de
réservation de séances de yoga, réalisée dans le cadre du projet 4
de la formation Lead Developer Java Angular d'OpenClassrooms :

**Testez et améliorez une application full-stack.**

Le frontend Angular communique avec une API REST développée
en Java et Spring Boot.

Le projet reprend le starter code fourni par OpenClassrooms et
intègre des améliorations relatives à la maintenabilité,
à l'architecture, à la sécurité, à l'interface utilisateur
et à la qualité logicielle.

Une stratégie de tests automatisés a été mise en place
avec Jest et Cypress afin de vérifier les comportements
applicatifs et de prévenir les régressions.

---

## 2. Fonctionnalités

L'application propose deux profils.

| Profil | Fonctionnalités |
|---|---|
| Utilisateur | Inscription, connexion, consultation des séances, participation aux séances et gestion de son compte |
| Administrateur | Connexion, consultation, création, modification et suppression des séances, gestion de son compte |

### Utilisateur

- Création d'un compte.
- Authentification.
- Consultation de la liste des séances.
- Consultation des détails d'une séance.
- Inscription à une séance.
- Désinscription d'une séance.
- Consultation des informations personnelles.
- Suppression de son propre compte.

### Administrateur

- Authentification.
- Consultation des séances.
- Création d'une séance.
- Modification d'une séance.
- Suppression d'une séance.
- Sélection d'un enseignant associé à une séance.
- Consultation des informations personnelles.

---

## 3. Stack technique

| Technologie | Version | Rôle |
|---|---|---|
| Angular | 19.2.25 | Framework frontend |
| Angular CLI | 19.2.27 | Outils de développement |
| Angular Material | 19.2.19 | Composants d'interface |
| Angular CDK | 19.2.19 | Composants et comportements génériques |
| TypeScript | 5.8.3 | Langage de développement |
| Node.js | 22.23.5 | Environnement JavaScript |
| npm | 10.9.9 | Gestion des dépendances |
| RxJS | 7.8.2 | Programmation réactive |
| Zone.js | 0.15.x | Gestion du contexte asynchrone |
| HTML | HTML5 | Structure des interfaces |
| CSS / SCSS | — | Présentation et mise en page |
| ESLint | 9.39.5 | Analyse statique |
| Angular ESLint | 19.8.1 | Règles spécifiques à Angular |
| TypeScript ESLint | 8.76.0 | Analyse du code TypeScript |
| Jest | 29.7.0 | Tests unitaires et d'intégration |
| Jest Marbles | 3.1.x | Tests des observables RxJS |
| Cypress | 15.21.2 | Tests end-to-end |
| Cypress Schematic | 4.3.0 | Intégration Cypress / Angular |
| Cypress Code Coverage | 3.14.7 | Collecte de la couverture E2E |
| NYC | 17.1.x | Génération des rapports de couverture |
| Istanbul | — | Instrumentation et mesure de couverture |
| Webpack | 5.x | Compilation et instrumentation |

Les versions des dépendances sont définies dans `package.json`
et verrouillées dans `package-lock.json`.

---

## 4. Architecture applicative

### 4.1 Architecture full-stack

```text
Navigateur
    |
    v
Angular — localhost:4200
    |
    | API REST / HTTP / JSON / JWT
    v
Spring Boot — localhost:8080
    |
    | Spring Data JPA / Hibernate
    v
MySQL — Docker / localhost:3307
```

Le frontend est responsable de la présentation des données,
des interactions utilisateur, de la navigation et de la
communication avec le backend.

Le backend reste responsable des règles métier, de la sécurité,
des autorisations et de la persistance des données.

### 4.2 Architecture frontend

```text
Utilisateur
     |
     v
Pages / Components
     |
     v
Services Angular
     |
     v
HttpClient
     |
     v
JWT Interceptor
     |
     v
API REST Spring Boot
```

Les guards contrôlent l'accès aux routes selon l'état
d'authentification de l'utilisateur.

L'intercepteur HTTP ajoute le JWT aux requêtes destinées
aux endpoints protégés.

Les contrôles frontend ne remplacent pas les vérifications
d'autorisation réalisées par le backend.

### 4.3 Organisation du code source

```text
src/
├── app/
│   ├── components/
│   ├── core/
│   │   ├── models/
│   │   └── service/
│   ├── guards/
│   ├── interceptors/
│   ├── pages/
│   ├── shared/
│   ├── app.component.ts
│   ├── app.config.ts
│   └── app.routes.ts
├── assets/
└── environments/
```

| Répertoire | Responsabilité |
|---|---|
| components | Composants applicatifs |
| core/models | Interfaces et modèles TypeScript |
| core/service | Services applicatifs et communication HTTP |
| guards | Protection des routes |
| interceptors | Interception des requêtes HTTP |
| pages | Pages et fonctionnalités |
| shared | Éléments partagés, notamment Angular Material |
| assets | Ressources statiques |
| environments | Configuration des environnements |

### 4.4 Organisation des fichiers de configuration

```text
front/
├── README.md
├── package.json
├── package-lock.json
├── angular.json
├── proxy.conf.json
├── jest.config.js
├── setup-jest.ts
├── cypress.config.ts
├── .nycrc
├── cypress/
└── src/
```

---

## 5. Prérequis

- Node.js 22.
- npm 10.x.
- Git.
- Google Chrome pour les tests Cypress en mode CI.
- Visual Studio Code, IntelliJ IDEA ou un autre IDE compatible
  TypeScript, facultatif.
- Backend Studio Yoga opérationnel pour l'utilisation réelle
  de l'application.

Le backend et MySQL ne sont pas nécessaires pour exécuter
les tests Jest et les scénarios Cypress utilisant une API simulée.

Vérifier les installations :

```bash
node -v
npm -v
git --version
```

---

## 6. Installation

Cloner le dépôt GitHub :

```bash
git clone https://github.com/CarolePerrier/studio-yoga.git
cd studio-yoga
git checkout feature/automated-tests
cd front
```

Installer les dépendances à partir du fichier de verrouillage :

```bash
npm ci
```

L'utilisation de `npm ci` permet de reproduire l'installation
à partir des versions définies dans `package-lock.json`.

Il n'est pas nécessaire d'installer Angular CLI, Jest ou Cypress
globalement pour utiliser les scripts npm du projet.

---

## 7. Démarrage de l'application

Démarrer préalablement Docker et le backend Spring Boot
conformément aux instructions du
[README backend](../back/README.md).

Depuis le répertoire `front` :

```bash
npm start
```

L'application est accessible à l'adresse :

```text
http://localhost:4200
```

Le serveur de développement Angular utilise le fichier
`proxy.conf.json` pour rediriger les requêtes `/api`
vers le backend :

```text
http://localhost:8080
```

Cette configuration permet au frontend de communiquer avec
l'API REST pendant le développement local.

---

## 8. Authentification et sécurité

L'authentification repose sur les JSON Web Tokens.

```text
Formulaire de connexion
          |
          v
Service d'authentification
          |
          v
POST /api/auth/login
          |
          v
Réponse du backend avec JWT
          |
          v
Gestion de la session utilisateur
          |
          v
JWT Interceptor
          |
          v
Requêtes HTTP authentifiées
```

### Principaux mécanismes

- Gestion de l'état de la session utilisateur.
- Protection des routes avec des guards.
- Transmission du JWT avec un intercepteur HTTP.
- Affichage des fonctionnalités selon le profil utilisateur.
- Validation des formulaires.
- Gestion des erreurs HTTP.
- Déconnexion et nettoyage de la session utilisateur.

La validation définitive des droits d'accès est réalisée
par Spring Security côté backend.

Les restrictions d'affichage du frontend ne constituent
pas à elles seules une protection de sécurité suffisante.

---

## 9. Principales améliorations — Exercice 1

### 9.1 Maintenabilité et bonnes pratiques Angular

- Gestion du désabonnement des observables avec
  `takeUntilDestroyed`.
- Renforcement du typage TypeScript.
- Ajout des types de retour explicites aux méthodes.
- Suppression des types `any` identifiés dans le code applicatif.
- Utilisation d'interfaces TypeScript.
- Amélioration de la gestion des erreurs HTTP.
- Simplification des composants et des services.
- Amélioration de la séparation des responsabilités.
- Application des principes SOLID.

### 9.2 Modernisation Angular

- Remplacement des directives structurelles `*ngIf` et `*ngFor`
  par `@if` et `@for`.
- Utilisation des composants standalone.
- Modernisation des mécanismes d'injection de dépendances.
- Mise à jour des dépendances Angular dans la branche 19.
- Suppression de la dépendance obsolète Angular Flex Layout.
- Remplacement des directives Flex Layout par du CSS natif.

### 9.3 Authentification et formulaires

- Amélioration de la gestion de la session utilisateur.
- Renforcement de la protection des routes.
- Utilisation d'un intercepteur HTTP pour transmettre le JWT.
- Amélioration de la validation des formulaires.
- Gestion des erreurs d'authentification et d'inscription.
- Correction de la navigation.
- Correction du comportement des formulaires de séances.

### 9.4 Interface utilisateur

- Amélioration de la mise en page des composants.
- Utilisation de CSS Flexbox et de styles SCSS.
- Amélioration de l'adaptation aux différentes tailles d'écran.
- Amélioration de certains attributs d'accessibilité.
- Conservation des fonctionnalités et de l'identité visuelle
  de l'application existante.

### 9.5 Qualité logicielle

- Modernisation de la configuration ESLint.
- Migration vers le format Flat Config.
- Alignement des versions Angular, Angular CLI et TypeScript.
- Suppression de dépendances obsolètes.
- Modernisation de la configuration Cypress.
- Validation de l'instrumentation de couverture E2E.

---

## 10. Stratégie de tests — Exercice 2

La stratégie de tests frontend repose sur trois niveaux
complémentaires.

```text
              +----------------------+
              | Tests End-to-End     |
              | Cypress              |
              +----------------------+
            +--------------------------+
            | Tests d'intégration      |
            | Jest / Angular TestBed   |
            +--------------------------+
          +------------------------------+
          | Tests unitaires              |
          | Jest                         |
          +------------------------------+
```

| Type de tests | Objectif | Outil |
|---|---|---|
| Tests unitaires | Vérifier un comportement isolé | Jest |
| Tests d'intégration | Vérifier la collaboration entre plusieurs composants | Jest / Angular TestBed |
| Tests E2E frontend | Vérifier les parcours utilisateurs dans un navigateur | Cypress |

Les tests couvrent les comportements nominaux, les cas limites,
les erreurs, la navigation et les restrictions d'accès.

---

## 11. Tests unitaires et d'intégration — Jest

### 11.1 Présentation

Jest est utilisé pour exécuter les tests automatisés
du code TypeScript applicatif.

Angular TestBed permet de configurer un environnement de test
adapté aux composants et services Angular.

Les dépendances peuvent être simulées afin de contrôler
les données, les réponses et les comportements utilisés
pendant les tests.

### 11.2 Configuration

La configuration Jest est définie dans :

```text
jest.config.js
setup-jest.ts
```

Les fichiers de tests sont identifiés par l'extension :

```text
.spec.ts
```

Ils sont organisés à proximité du code applicatif testé.

### 11.3 Méthodologie

Les tests suivent notamment le principe AAA :

```text
Arrange : préparer les données et les dépendances.
Act     : exécuter le comportement testé.
Assert  : vérifier le résultat obtenu.
```

Les principales techniques utilisées sont :

- Assertions Jest.
- Fonctions simulées avec `jest.fn()`.
- Espions avec `jest.spyOn()`.
- Simulation des dépendances.
- Angular TestBed.
- Simulation des requêtes et réponses HTTP.
- Tests des observables RxJS.
- Tests des interactions entre composants et services.
- Vérification des comportements asynchrones.
- Vérification des cas d'erreur.

### 11.4 Périmètre des tests

Les tests couvrent notamment :

| Périmètre | Comportements vérifiés |
|---|---|
| Composants | Initialisation, interactions et comportements |
| Services | Traitements applicatifs et requêtes HTTP |
| Authentification | Connexion, inscription et erreurs |
| Session utilisateur | État de connexion et déconnexion |
| Guards | Autorisation ou refus de navigation |
| Intercepteur JWT | Transmission du token |
| Formulaires | Validation et soumission |
| Séances | Consultation, création, modification et suppression |
| Participations | Inscription et désinscription |
| Compte utilisateur | Consultation et suppression |
| Routes | Configuration et navigation |
| Configuration applicative | Initialisation des dépendances Angular |

### 11.5 Exécution des tests

Depuis le répertoire `front` :

```bash
npm test
```

Exécution en mode surveillance :

```bash
npm run test:watch
```

Exécution d'un fichier de tests spécifique :

```bash
npm test -- --runTestsByPath chemin/vers/fichier.spec.ts
```

Exécution des tests avec génération des rapports de couverture :

```bash
npm run test:coverage
```

Cette dernière commande utilise Jest en mode séquentiel
avec l'option de mesure de couverture.

### 11.6 Résultats définitifs

| Indicateur | Résultat |
|---|---:|
| Suites de tests | 18 |
| Tests exécutés | 186 |
| Tests réussis | 186 |
| Tests échoués | 0 |
| Taux de réussite | 100 % |

### 11.7 Proportion des tests d'intégration

Au minimum 60 tests ont été identifiés comme tests
d'intégration parmi les 186 tests Jest.

```text
60 / 186 x 100 = 32,26 %
```

| Indicateur | Résultat |
|---|---:|
| Nombre total de tests | 186 |
| Tests d'intégration identifiés | 60 minimum |
| Proportion | 32,26 % minimum |
| Seuil demandé | 30 % |

Le seuil minimal de tests d'intégration demandé
par OpenClassrooms est respecté.

Le décompte retenu est conservateur et repose sur
les scénarios explicitement identifiés comme tests
d'intégration.

### 11.8 Couverture du code Jest

| Indicateur | Éléments couverts | Couverture |
|---|---:|---:|
| Instructions | 354 / 354 | 100 % |
| Branches | 42 / 42 | 100 % |
| Fonctions | 82 / 82 | 100 % |
| Lignes | 328 / 328 | 100 % |

Les quatre indicateurs dépassent le seuil de 80 %
demandé par OpenClassrooms.

### 11.9 Rapports de couverture Jest

Rapport HTML :

```text
coverage/jest/index.html
```

Rapport LCOV :

```text
coverage/jest/lcov.info
```

Sous Windows PowerShell, ouvrir le rapport HTML :

```powershell
Invoke-Item coverage/jest/index.html
```

Les rapports sont générés localement et ne sont pas
versionnés dans Git.

### 11.10 Périmètre de couverture Jest

La mesure porte sur le code TypeScript applicatif inclus
dans la configuration Jest, notamment les fichiers
situés sous :

```text
src/app/
```

Les fichiers de tests et les fichiers de déclaration
TypeScript sont exclus de la mesure.

Les résultats ne représentent pas une couverture exhaustive
des fichiers HTML, CSS, SCSS ou des fichiers de configuration
situés en dehors du périmètre analysé.

Une couverture de 100 % signifie que tous les éléments
mesurés ont été exécutés pendant les tests.

Elle ne garantit pas à elle seule l'absence d'anomalies.

---

## 12. Tests End-to-End — Cypress

### 12.1 Présentation

Cypress permet de vérifier les comportements de l'application
depuis un navigateur en reproduisant les interactions
d'un utilisateur.

Les tests vérifient notamment :

- La navigation entre les pages.
- Les interactions avec les formulaires.
- Les messages affichés.
- Les requêtes HTTP émises.
- Les restrictions d'accès.
- Les comportements en cas d'erreur.
- Les parcours utilisateur et administrateur.

### 12.2 Organisation des tests Cypress

```text
cypress/
├── e2e/
├── fixtures/
│   ├── admin.json
│   ├── user.json
│   ├── sessions.json
│   └── teachers.json
├── support/
│   ├── commands.ts
│   └── e2e.ts
├── coverage.webpack.ts
└── tsconfig.json
```

| Élément | Responsabilité |
|---|---|
| e2e | Scénarios de tests |
| fixtures | Données de test réutilisables |
| support | Configuration et commandes personnalisées |
| coverage.webpack.ts | Instrumentation du code |
| tsconfig.json | Configuration TypeScript des tests Cypress |

La configuration principale est définie dans :

```text
cypress.config.ts
```

### 12.3 Simulation de l'API REST

Les tests utilisent principalement `cy.intercept()` pour
intercepter les requêtes HTTP et simuler les réponses
du backend.

```text
Cypress
   |
   v
Navigateur
   |
   v
Application Angular réelle
   |
   v
Requêtes HTTP
   |
   v
cy.intercept()
   |
   v
Réponses API simulées
```

Les fixtures fournissent des données représentatives
des utilisateurs, des enseignants et des séances.

Cette approche permet :

- De rendre les scénarios reproductibles.
- De contrôler précisément les données utilisées.
- De simuler les réponses HTTP nominales.
- De simuler les erreurs du backend.
- De limiter les dépendances entre les scénarios.
- D'exécuter les tests sans base de données réelle.
- De vérifier le comportement du frontend indépendamment
  de la disponibilité du backend.

Ces scénarios constituent des tests end-to-end du frontend.

Ils ne constituent pas des tests end-to-end de l'ensemble
de la chaîne full-stack avec un backend réel.

Les tests d'intégration Java avec Testcontainers complètent
cette stratégie en vérifiant le fonctionnement réel de l'API
et de la persistance MySQL.

### 12.4 Commandes personnalisées

Les commandes Cypress réutilisables sont définies dans :

```text
cypress/support/commands.ts
```

Une commande de connexion permet notamment de centraliser
les interactions avec le formulaire d'authentification.

Cette organisation réduit la duplication et améliore
la lisibilité des scénarios.

Les mots de passe utilisés pendant les tests sont des
données de démonstration réservées aux scénarios automatisés.

### 12.5 Suites de tests Cypress

| Suite | Périmètre | Nombre de tests |
|---|---|---:|
| login | Connexion, validation et erreurs | 10 |
| register | Inscription, validation et erreurs | 21 |
| sessions-list | Liste des séances et accès aux fonctionnalités | 12 |
| session-detail | Détails, participations et suppression | 15 |
| session-form | Création, modification et validation | 24 |
| me | Compte utilisateur et suppression | 12 |
| navigation | Routes, guards et restrictions d'accès | 20 |
| **Total** | | **114** |

Les scénarios couvrent les différents écrans
et parcours applicatifs du frontend.

### 12.6 Exécution interactive

Depuis le répertoire `front` :

```bash
npm run e2e
```

Ce mode permet d'observer les interactions dans le navigateur,
d'inspecter les commandes Cypress et de déboguer les scénarios.

### 12.7 Exécution automatisée

```bash
npm run e2e:ci
```

Cette commande utilise la configuration Angular dédiée
aux tests E2E et lance Cypress en mode headless.

Google Chrome doit être disponible pour cette configuration.

Le serveur Angular instrumenté est utilisé afin de collecter
les données de couverture pendant les tests.

Il n'est pas nécessaire de démarrer le backend Spring Boot
ou MySQL pour les scénarios utilisant une API simulée.

### 12.8 Instrumentation de la couverture

La couverture E2E repose sur les outils suivants :

- Istanbul.
- NYC.
- Cypress Code Coverage.
- Webpack.
- Coverage Istanbul Loader.

Le fichier :

```text
cypress/coverage.webpack.ts
```

permet d'instrumenter le code applicatif pendant
la compilation dédiée aux tests Cypress.

La collecte des données de couverture est intégrée
à la configuration Cypress.

```text
Code TypeScript
       |
       v
Compilation Webpack
       |
       v
Instrumentation Istanbul
       |
       v
Application Angular instrumentée
       |
       v
Exécution des tests Cypress
       |
       v
Collecte des données de couverture
       |
       v
Rapports HTML / LCOV
```

### 12.9 Génération des rapports

Exécuter les tests :

```bash
npm run e2e:ci
```

Puis générer ou actualiser les rapports de couverture :

```bash
npm run e2e:coverage
```

Rapport HTML :

```text
coverage/lcov-report/index.html
```

Rapport LCOV :

```text
coverage/lcov.info
```

Données intermédiaires :

```text
.nyc_output/
```

Sous Windows PowerShell, ouvrir le rapport HTML :

```powershell
Invoke-Item coverage/lcov-report/index.html
```

Les rapports et les données intermédiaires de couverture
sont exclus du versionnement Git.

### 12.10 Résultats définitifs

| Indicateur | Résultat |
|---|---:|
| Suites de tests | 7 |
| Tests exécutés | 114 |
| Tests réussis | 114 |
| Tests échoués | 0 |
| Tests ignorés | 0 |
| Taux de réussite | 100 % |

### 12.11 Couverture du code Cypress

| Indicateur | Éléments couverts | Couverture |
|---|---:|---:|
| Instructions | 212 / 229 | 92,57 % |
| Branches | 78 / 88 | 88,63 % |
| Fonctions | 84 / 90 | 93,33 % |
| Lignes | 196 / 213 | 92,01 % |

Tous les indicateurs dépassent le seuil de 80 %
demandé par OpenClassrooms.

### 12.12 Évolution de la couverture Cypress

La configuration Cypress avait été modernisée et validée
à la fin de l'exercice 1 avec un premier scénario de connexion.

| Indicateur | Exercice 1 | Exercice 2 |
|---|---:|---:|
| Tests réussis | 1 | 114 |
| Instructions | 35,49 % | 92,57 % |
| Branches | 26,13 % | 88,63 % |
| Fonctions | 35,16 % | 93,33 % |
| Lignes | 30,69 % | 92,01 % |

L'exercice 2 a permis d'étendre les tests à l'ensemble
des principaux écrans et parcours utilisateurs.

Les mesures restent dépendantes du périmètre instrumenté
et de la configuration de couverture utilisée.

### 12.13 Contrôle automatique des seuils de couverture

La configuration NYC est définie dans le fichier :

`front/.nycrc`

Elle cible le code TypeScript applicatif situé dans
`src/app/`, en excluant les fichiers de tests et les
fichiers de déclaration TypeScript.

Les seuils globaux suivants sont configurés :

| Indicateur | Seuil minimal |
|---|---:|
| Instructions | 80 % |
| Branches | 80 % |
| Fonctions | 80 % |
| Lignes | 80 % |

Depuis le répertoire `front`, vérifier les seuils :

```bash
npx nyc check-coverage
```

Un code de sortie égal à 0 indique que les seuils
de couverture sont respectés.

Un code de sortie non nul signale notamment
qu'un seuil de couverture n'est pas atteint.

Cette configuration complète les contrôles automatiques
déjà mis en place avec Jest et JaCoCo.

Elle permet de détecter automatiquement une couverture
insuffisante et facilite une future intégration continue.

---

## 13. Bilan global des tests frontend

### 13.1 Résultats

| Technologie | Suites | Tests | Réussis | Échecs |
|---|---:|---:|---:|---:|
| Jest | 18 | 186 | 186 | 0 |
| Cypress | 7 | 114 | 114 | 0 |
| **Total** | **25** | **300** | **300** | **0** |

### 13.2 Couverture

| Indicateur | Jest | Cypress | Seuil demandé |
|---|---:|---:|---:|
| Instructions | 100 % | 92,57 % | 80 % |
| Branches | 100 % | 88,63 % | 80 % |
| Fonctions | 100 % | 93,33 % | 80 % |
| Lignes | 100 % | 92,01 % | 80 % |

Les périmètres et les mécanismes de mesure de Jest et Cypress
sont différents.

Leurs pourcentages de couverture ne doivent donc pas être
additionnés ou moyennés pour obtenir une couverture globale.

### 13.3 Validation des objectifs pédagogiques

| Critère | Résultat |
|---|---|
| Tests Jest exécutés sans erreur | Validé |
| Au minimum 30 % de tests d'intégration Jest | Validé — 32,26 % minimum |
| Couverture Jest supérieure ou égale à 80 % | Validé |
| Tests Cypress des écrans frontend | Validé |
| Tests Cypress exécutés sans erreur | Validé |
| Couverture Cypress supérieure ou égale à 80 % | Validé |
| Rapports de couverture générés | Validé |

---

## 14. Analyse statique avec ESLint

ESLint permet d'analyser le code source afin d'identifier
les problèmes de syntaxe, de qualité et de maintenabilité.

La configuration utilise le format Flat Config.

L'analyse porte notamment sur les fichiers TypeScript
et les templates HTML applicatifs.

Exécuter l'analyse :

```bash
npm run lint
```

L'analyse ESLint finale est réussie sans erreur.

---

## 15. Vérification TypeScript

La configuration TypeScript des tests Cypress est
indépendante de celle des tests Jest.

Elle est disponible dans :

```text
cypress/tsconfig.json
```

Vérifier la compilation TypeScript des tests Cypress
sans générer de fichiers JavaScript :

```bash
npx tsc --project cypress/tsconfig.json --noEmit
```

Cette vérification permet notamment de contrôler :

- Les types utilisés dans les scénarios Cypress.
- Les commandes personnalisées.
- Les imports.
- La compatibilité des fichiers de configuration.
- Les erreurs de compilation TypeScript.

La vérification finale est réussie.

---

## 16. Compilation Angular

Générer le build de production :

```bash
npm run build
```

Les fichiers compilés sont générés dans :

```text
dist/yoga/
```

La compilation finale est réussie.

Un avertissement non bloquant concernant la taille
du bundle initial reste présent.

---

## 17. Commandes disponibles

Toutes les commandes suivantes sont à exécuter
depuis le répertoire `front`.

| Commande | Description |
|---|---|
| npm ci | Installation reproductible des dépendances |
| npm start | Démarrage du serveur Angular |
| npm run build | Compilation de production |
| npm run lint | Analyse statique ESLint |
| npm test | Exécution des tests Jest |
| npm run test:watch | Exécution Jest en mode surveillance |
| npm run test:coverage | Tests Jest et rapports de couverture |
| npm run e2e | Exécution interactive des tests Cypress |
| npm run e2e:ci | Exécution automatisée des tests Cypress |
| npm run e2e:coverage | Génération des rapports de couverture E2E |
| npm run cypress:open | Ouverture directe de Cypress |
| npm run cypress:run | Exécution directe de Cypress |
| npx nyc check-coverage | Vérification des seuils de couverture Cypress |

Les commandes `e2e` et `e2e:ci` sont à privilégier
pour utiliser l'intégration Angular et la configuration
d'instrumentation prévue par le projet.

Les commandes Cypress directes peuvent nécessiter
le démarrage préalable d'un serveur Angular adapté.

---

## 18. Vérification complète du frontend

Depuis le répertoire `front` :

```bash
npm ci
npm run lint
npm run test:coverage
npx tsc --project cypress/tsconfig.json --noEmit
npm run e2e:ci
npm run e2e:coverage
npx nyc check-coverage
npm run build
```

Cette procédure permet de vérifier :

1. L'installation des dépendances.
2. La qualité statique du code.
3. Les tests unitaires et d'intégration.
4. La couverture Jest.
5. La compilation TypeScript des tests Cypress.
6. Les parcours utilisateurs E2E.
7. La couverture Cypress.
8. La compilation de production.

---

## 19. Vérifications fonctionnelles manuelles

Des tests manuels de non-régression ont également été
réalisés sur les principaux parcours applicatifs avec
les profils administrateur et utilisateur.

| Vérification | Résultat |
|---|---|
| Démarrage Angular | Réussi |
| Compilation de production | Réussie |
| Analyse ESLint | Réussie |
| Authentification | Fonctionnelle |
| Navigation | Fonctionnelle |
| Consultation des séances | Fonctionnelle |
| Gestion des séances | Fonctionnelle |
| Gestion des participations | Fonctionnelle |
| Gestion des comptes utilisateurs | Fonctionnelle |

Les vérifications manuelles complètent les tests automatisés
et permettent notamment d'explorer les comportements
de l'application avec le backend réel.

---

## 20. Points de vigilance et améliorations futures

### 20.1 Performances

Le build de production est fonctionnel, mais présente
un avertissement concernant la taille du bundle initial.

| Indicateur | Valeur |
|---|---:|
| Taille brute du bundle initial | 812,61 kB |
| Taille de transfert estimée | 166,18 kB |
| Seuil d'avertissement configuré | 500 kB |

L'optimisation complémentaire du bundle pourrait notamment
porter sur le chargement différé des fonctionnalités
et l'analyse des dépendances.

### 20.2 Dépendances et sécurité

La mise à jour des dépendances a permis de réduire
le nombre de vulnérabilités signalées par npm audit.

| Audit | Résultat |
|---|---:|
| Audit initial | 118 vulnérabilités signalées |
| Audit après modernisation Cypress | 82 vulnérabilités signalées |
| Audit des dépendances de production | 8 vulnérabilités signalées |

Ces valeurs correspondent aux audits réalisés pendant
le développement du projet.

Elles peuvent évoluer selon les nouvelles alertes publiées
et les versions des dépendances installées.

Certaines corrections proposées par npm audit nécessitent
des mises à jour majeures susceptibles d'introduire
des incompatibilités.

La version Angular 19 est conservée conformément
au périmètre pédagogique du projet.

Aucune mise à jour forcée susceptible de déstabiliser
l'application n'a été appliquée.

Ces résultats ne constituent pas une certification
de sécurité.

Pour consulter l'état actuel des dépendances :

```bash
npm audit
```

Pour limiter l'analyse aux dépendances de production :

```bash
npm audit --omit=dev
```

### 20.3 Compatibilité Cypress Code Coverage

Un avertissement lié à l'utilisation de `Cypress.env()`
peut apparaître pendant l'exécution des tests.

Cet avertissement est notamment lié à la dépendance
`@cypress/code-coverage`.

La désactivation de cette API a été testée, mais entraîne
une incompatibilité avec la version actuelle du plugin
de couverture.

La configuration compatible a donc été conservée.

Cet avertissement n'empêche pas l'exécution des tests
ni la génération des rapports de couverture.

Aucune donnée sensible réelle ne doit être placée
dans les variables Cypress.

### 20.4 Tests full-stack

Les tests Cypress utilisent une API simulée.

Des scénarios supplémentaires avec le backend Spring Boot
et une véritable base MySQL pourraient compléter
la stratégie actuelle.

### 20.5 Couverture du code

Les résultats de couverture dépassent les seuils
pédagogiques demandés.

Des tests complémentaires pourraient néanmoins être ajoutés
en fonction de l'évolution des fonctionnalités
et des risques de régression.

L'objectif reste de vérifier les comportements pertinents
plutôt que d'augmenter artificiellement les pourcentages
de couverture.

### 20.6 Intégration continue

Un pipeline CI pourrait automatiser :

- L'installation des dépendances.
- L'analyse ESLint.
- Les tests Jest.
- Les tests Cypress.
- La génération des rapports de couverture.
- La compilation Angular.
- La surveillance des dépendances.
- La publication des résultats.

---

## 21. Documentation complémentaire

- [Documentation principale](../README.md)
- [Documentation backend Java / Spring Boot](../back/README.md)

---

## 22. Auteur

**Carole Perrier**

Formation Lead Developer Java Angular — OpenClassrooms

Projet 4 — Testez et améliorez une application full-stack

- Exercice 1 : Améliorez le code existant.
- Exercice 2 : Implémentez les tests automatisés.

---

**300 tests frontend réussis.**

**186 tests Jest — 100 % de couverture.**

**114 tests Cypress — Plus de 88 % sur chaque indicateur.**

**32,26 % minimum de tests d'intégration Jest.**

**Analyse ESLint et compilation Angular réussies.**

**Tous les objectifs de tests et de couverture validés.**
