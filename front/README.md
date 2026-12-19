# Studio Yoga — Frontend Angular

## Présentation du projet

Studio Yoga est une application web full-stack de gestion et de réservation de séances de yoga, réalisée dans le cadre du projet 4 de la formation Lead Developer Java Angular d'OpenClassrooms : **Testez et améliorez une application full-stack**.

Le frontend Angular communique avec une API REST développée en Java et Spring Boot.

L'application propose deux profils :

| Profil | Fonctionnalités |
|---|---|
| Utilisateur | Inscription, connexion, consultation des séances, participation aux séances et gestion de son compte |
| Administrateur | Connexion, consultation, création, modification et suppression des séances, gestion de son compte |

## Stack technique

| Technologie | Version |
|---|---|
| Angular | 19.2.25 |
| Angular CLI | 19.2.27 |
| Angular Material | 19.2.19 |
| TypeScript | 5.8.3 |
| Node.js | 22.23.5 |
| npm | 10.9.9 |
| RxJS | 7.8.2 |
| ESLint | 9.39.5 |
| Angular ESLint | 19.8.1 |
| Jest | 29.7.0 |
| Cypress | 15.21.2 |
| Cypress Code Coverage | 3.14.7 |
| HTML | HTML5 |
| CSS | CSS / SCSS |

Les versions des dépendances sont définies dans `package.json` et verrouillées dans `package-lock.json`.

## Architecture du frontend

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
| interceptors | Interception des requêtes HTTP et ajout du JWT |
| pages | Pages et fonctionnalités de l'application |
| shared | Éléments partagés, notamment Angular Material |
| assets | Ressources statiques |
| environments | Configuration des environnements |

## Prérequis

- Node.js 22.
- npm.
- Git.
- Visual Studio Code, IntelliJ IDEA ou un autre IDE compatible TypeScript.
- Google Chrome pour l'exécution des tests E2E en mode CI.
- Backend Studio Yoga opérationnel pour l'utilisation réelle de l'application.

## Installation

Cloner le dépôt :

```bash
git clone -b refactor/fullstack https://github.com/CarolePerrier/studio-yoga.git
cd studio-yoga/front
```

Installer les dépendances à partir du fichier de verrouillage :

```bash
npm ci
```

## Démarrage de l'application

Démarrer préalablement Docker Desktop et le backend Spring Boot conformément aux instructions du README backend.

Depuis le répertoire `front`, exécuter :

```bash
npm start
```

L'application est accessible à l'adresse :

```text
http://localhost:4200
```

Le serveur de développement Angular utilise le fichier `proxy.conf.json` pour rediriger les requêtes `/api` vers le backend :

```text
http://localhost:8080
```

## Architecture full-stack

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

## Principales améliorations — Exercice 1

### Maintenabilité et bonnes pratiques Angular

- Gestion du désabonnement des observables avec `takeUntilDestroyed`.
- Renforcement du typage TypeScript.
- Ajout des types de retour explicites aux méthodes.
- Suppression des types `any` identifiés dans le code applicatif.
- Utilisation d'interfaces TypeScript.
- Amélioration de la gestion des erreurs HTTP.
- Simplification des composants et des services.
- Amélioration de la séparation des responsabilités.
- Application des principes SOLID.

### Modernisation Angular

- Remplacement des directives structurelles `*ngIf` et `*ngFor` par `@if` et `@for`.
- Utilisation des composants standalone.
- Modernisation des mécanismes d'injection de dépendances.
- Mise à jour des dépendances Angular dans la branche 19.
- Suppression de la dépendance obsolète Angular Flex Layout.
- Remplacement des directives Flex Layout par du CSS natif.

### Authentification et formulaires

- Amélioration de la gestion de la session utilisateur.
- Renforcement de la protection des routes.
- Utilisation d'un intercepteur HTTP pour transmettre le JWT.
- Amélioration de la validation des formulaires.
- Gestion des erreurs d'authentification et d'inscription.
- Correction de la navigation et du comportement des formulaires de séances.

### Interface utilisateur

- Amélioration de la mise en page des composants.
- Utilisation de CSS Flexbox et de styles SCSS.
- Amélioration de l'adaptation aux différentes tailles d'écran.
- Amélioration de certains attributs d'accessibilité.
- Conservation des fonctionnalités et de l'identité visuelle de l'application existante.

### Qualité logicielle

- Modernisation de la configuration ESLint.
- Migration vers le format Flat Config.
- Alignement des versions Angular, Angular CLI et TypeScript.
- Suppression de dépendances obsolètes.
- Modernisation de la configuration Cypress.
- Validation du fonctionnement de l'instrumentation de couverture E2E.

## Compilation

Générer le build de production :

```bash
npm run build
```

Les fichiers compilés sont générés dans :

```text
dist/yoga/
```

## Analyse statique avec ESLint

Exécuter l'analyse du code applicatif :

```bash
npm run lint
```

À la clôture de l'exercice 1, l'analyse ESLint des fichiers TypeScript et HTML applicatifs est réussie sans erreur.

## Tests unitaires — Jest

Exécuter les tests unitaires :

```bash
npm test
```

Exécuter les tests en mode surveillance :

```bash
npm run test:watch
```

Le starter code contient des tests unitaires existants.

Leur adaptation à l'architecture Angular actuelle, leur correction et leur enrichissement sont prévus dans l'exercice 2.

## Tests End-to-End — Cypress

Lancer les tests E2E en mode interactif :

```bash
npm run e2e
```

Lancer les tests E2E en mode automatisé :

```bash
npm run e2e:ci
```

Générer le rapport de couverture après l'exécution des tests :

```bash
npm run e2e:coverage
```

Le rapport HTML est disponible dans :

```text
coverage/lcov-report/index.html
```

Les données intermédiaires de couverture sont générées dans :

```text
.nyc_output/
```

Ces répertoires sont exclus du versionnement Git.

## État des tests à la clôture de l'exercice 1

La configuration Cypress a été modernisée et validée avec un scénario de connexion réussie utilisant des réponses API simulées.

| Indicateur | Résultat |
|---|---|
| Tests E2E exécutés | 1 |
| Tests réussis | 1 |
| Tests échoués | 0 |
| Couverture des instructions | 35,49 % |
| Couverture des branches | 26,13 % |
| Couverture des fonctions | 35,16 % |
| Couverture des lignes | 30,69 % |

Ces résultats constituent une première mesure de référence avant l'exercice 2. Ils ne représentent pas encore une couverture complète de l'application ni une validation automatisée du backend réel.

## Vérifications fonctionnelles

Des tests manuels de non-régression ont été réalisés sur les principaux parcours applicatifs avec les profils administrateur et utilisateur.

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
| Test E2E de connexion | Réussi |

## Points de vigilance et améliorations futures

### Tests automatisés

- Correction et enrichissement des tests unitaires Jest.
- Développement de scénarios Cypress complémentaires.
- Augmentation de la couverture de code.
- Mise en place d'une stratégie de tests automatisés complète.

### Performances

Le build de production est fonctionnel, mais présente un avertissement concernant la taille du bundle initial.

| Indicateur | Valeur |
|---|---|
| Taille brute du bundle initial | 812,61 kB |
| Taille de transfert estimée | 166,18 kB |
| Seuil d'avertissement configuré | 500 kB |

L'optimisation complémentaire du bundle pourra être étudiée ultérieurement.

### Dépendances et sécurité

La mise à jour des dépendances a permis de réduire le nombre de vulnérabilités signalées par npm audit.

| Audit | Résultat |
|---|---|
| Audit initial | 118 vulnérabilités signalées |
| Audit après modernisation Cypress | 82 vulnérabilités signalées |
| Audit des dépendances de production | 8 vulnérabilités signalées |

Certaines vulnérabilités résiduelles nécessitent une migration majeure d'Angular selon npm audit.

La version Angular 19 est conservée conformément au périmètre pédagogique du projet. Aucune mise à jour forcée susceptible d'introduire des incompatibilités n'a été appliquée.

Ces résultats d'audit ne constituent pas une certification de sécurité.

## Auteur

Carole Perrier

Formation Lead Developer Java Angular — OpenClassrooms

Projet 4 — Testez et améliorez une application full-stack

Exercice 1 — Améliorez le code existant
