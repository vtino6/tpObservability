# Application de Profilage d'Utilisateurs

Application Java Spring Boot avec interface web React pour la gestion d'utilisateurs et de produits, incluant un système de profilage basé sur l'analyse des logs et traces.

## Table des matières

1. [Vue d'ensemble](#vue-densemble)
2. [Architecture](#architecture)
3. [Prérequis](#prérequis)
4. [Installation](#installation)
5. [Configuration](#configuration)
6. [Utilisation](#utilisation)
7. [Structure du projet](#structure-du-projet)
8. [Système de logging et profilage](#système-de-logging-et-profilage)
9. [OpenTelemetry et traces](#opentelemetry-et-traces)
10. [API REST](#api-rest)

## Vue d'ensemble

Cette application permet de :

- Créer et gérer des utilisateurs
- Gérer un catalogue de produits
- Générer automatiquement des profils d'utilisateurs basés sur leurs interactions
- Visualiser les traces OpenTelemetry depuis le frontend

### Fonctionnalités principales

- **Gestion d'utilisateurs** : Création avec ID, nom, âge, email, mot de passe
- **Gestion de produits** : CRUD complet (créer, lire, mettre à jour, supprimer)
- **Profilage automatique** : Classification des utilisateurs (READ_HEAVY, WRITE_HEAVY, PRICE_SEARCHER, BALANCED)
- **Logging structuré** : Logs JSON pour analyse
- **Traces distribuées** : OpenTelemetry pour le frontend et backend
- **Interface web** : React avec visualisation des profils

## Architecture

### Backend (Spring Boot)

- **Framework** : Spring Boot 3.2.0
- **Base de données** : PostgreSQL
- **ORM** : JPA/Hibernate
- **Logging** : SLF4J avec Logback
- **AOP** : Spring AOP pour l'instrumentation runtime
- **API** : REST avec JSON

### Frontend (React)

- **Framework** : React 18
- **HTTP Client** : Axios
- **Observabilité** : OpenTelemetry avec export Zipkin
- **Port** : 3000

### Système de profilage (LPS)

- **Parser de logs** : Conversion JSON → LogEntry structurés
- **Constructeur de profils** : Agrégation des logs par utilisateur
- **Pattern Builder** : Construction des composants LPS (Timestamp, User, Action, Context, Result, Event)

## Prérequis

### Backend

- Java 17 ou supérieur
- Maven 3.6+
- PostgreSQL 12+ (sur localhost:5432)

### Frontend

- Node.js 16+ et npm
- Navigateur moderne (Chrome, Firefox, Safari)

### Optionnel (pour les traces)

- Zipkin (pour visualiser les traces)
  - Télécharger depuis https://zipkin.io/pages/quickstart.html
  - Ou utiliser Docker : `docker run -d -p 9411:9411 openzipkin/zipkin`

## Installation

### 1. Cloner ou extraire le projet

```bash
cd /chemin/vers/projet
```

### 2. Configuration de la base de données

#### Créer la base de données PostgreSQL

```bash
psql -U votre_utilisateur -d postgres
```

```sql
CREATE DATABASE userprofilingdb;
\q
```

#### Configurer les credentials

Éditer `src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/userprofilingdb
spring.datasource.username=votre_utilisateur
spring.datasource.password=votre_mot_de_passe
```

### 3. Compiler le backend

```bash
mvn clean install
```

### 4. Installer les dépendances frontend

```bash
cd frontend
npm install
cd ..
```

## Configuration

### Backend

Le fichier `src/main/resources/application.properties` contient :

```properties
# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/userprofilingdb
spring.datasource.username=votre_utilisateur
spring.datasource.password=

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Server
server.port=8080
```

### Frontend

Le fichier `frontend/package.json` contient la configuration du proxy pour l'API backend.

Pour modifier l'endpoint OpenTelemetry, éditer `frontend/src/telemetry.js` :

```javascript
const ZIPKIN_ENDPOINT = "http://localhost:9411/api/v2/spans";
```

## Utilisation

### Démarrer le backend

```bash
mvn spring-boot:run
```

Le backend démarre sur `http://localhost:8080`

### Démarrer le frontend

Dans un nouveau terminal :

```bash
cd frontend
npm start
```

Le frontend démarre sur `http://localhost:3000`

### Démarrer Zipkin (optionnel)

```bash
java -jar zipkin.jar
```

Ou avec Docker :

```bash
docker run -d -p 9411:9411 openzipkin/zipkin
```

Zipkin est accessible sur `http://localhost:9411`

### Utilisation de l'interface web

1. Ouvrir `http://localhost:3000` dans le navigateur
2. **Onglet Profiles** : Visualiser les profils d'utilisateurs générés
3. **Onglet Users** : Créer de nouveaux utilisateurs
4. **Onglet Products** : Gérer les produits (CRUD)

### Génération de profils

Les profils sont générés automatiquement :

- Après chaque opération, les logs sont écrits dans `logs/user-operations.json`
- Un service planifié génère les profils toutes les 5 minutes
- Les profils sont sauvegardés dans `profiles/user-{id}-profile.json`

Pour forcer la génération via l'API :

```bash
curl -X POST http://localhost:8080/api/profiles/generate
```

### Visualisation des traces

1. Démarrer Zipkin
2. Utiliser l'interface web (les traces sont automatiquement envoyées)
3. Ouvrir Zipkin UI : `http://localhost:9411`
4. Rechercher les traces par service : `user-profiling-frontend` ou `user-profiling-backend`

## Structure du projet

```
tpobs/
├── src/main/java/com/example/userprofiling/
│   ├── entity/              # Entités JPA (User, Product)
│   ├── repository/          # Repositories Spring Data
│   ├── service/             # Logique métier
│   ├── controller/          # Contrôleurs REST
│   ├── cli/                # Interface ligne de commande
│   ├── config/              # Configuration (CORS)
│   ├── exception/           # Exceptions personnalisées
│   └── profiling/           # Système de profilage
│       ├── aspect/          # Aspect AOP pour logging
│       ├── interceptor/     # Intercepteur de logging
│       ├── lps/             # Log Processing System
│       │   ├── components/  # Composants LPS (Builder pattern)
│       │   ├── parser/      # Parser de logs JSON
│       │   ├── constructor/ # Constructeur de profils
│       │   └── service/    # Service LPS
│       ├── controller/      # API pour les profils
│       └── service/         # Service de génération de profils
├── src/main/resources/
│   ├── application.properties
│   └── logback-spring.xml   # Configuration Logback
├── frontend/
│   ├── src/
│   │   ├── components/      # Composants React
│   │   ├── services/        # Services API
│   │   └── telemetry.js     # Configuration OpenTelemetry
│   └── package.json
├── logs/                    # Logs générés
│   ├── application.log
│   ├── user-operations.json # Logs structurés JSON
│   └── user-profiling.log
├── profiles/                # Profils générés
│   └── user-*-profile.json
├── pom.xml
└── README.md
```

## Système de logging et profilage

### Logging structuré

Les opérations sont loggées dans `logs/user-operations.json` au format JSON avec :

- Timestamp
- User ID et nom
- Type d'opération (READ, WRITE, SEARCH)
- Méthode et classe
- Durée d'exécution
- Contexte (paramètres, prix de produit, etc.)

### Log Processing System (LPS)

Le LPS utilise le pattern Builder pour construire des entrées de log structurées :

1. **LogParser** : Parse `logs/user-operations.json` → `List<LogEntry>`
2. **ProfileConstructor** : Agrège les logs par utilisateur → `UserProfile`
3. **Composants LPS** :
   - `TimestampInfo` : Horodatage
   - `UserInfo` : Informations utilisateur
   - `ActionInfo` : Détails de l'opération
   - `ContextInfo` : Contexte d'exécution
   - `ResultInfo` : Résultat de l'opération
   - `EventInfo` : Type et statut d'événement

### Types de profils

Les utilisateurs sont classifiés selon leurs interactions :

- **READ_HEAVY** : Principalement des opérations de lecture
- **WRITE_HEAVY** : Principalement des opérations d'écriture
- **PRICE_SEARCHER** : Recherche fréquente de produits chers
- **BALANCED** : Mix équilibré d'opérations

### Format des profils

Les profils sont sauvegardés en JSON dans `profiles/user-{id}-profile.json` :

```json
{
  "userId": 1,
  "userInfo": { ... },
  "profileType": "READ_HEAVY",
  "statistics": {
    "totalOperations": 50,
    "readOperations": 40,
    "writeOperations": 10,
    "readWriteRatio": 4.0,
    ...
  },
  "operationBreakdown": { ... },
  "profileGeneratedAt": "2025-12-22T10:00:00"
}
```

## OpenTelemetry et traces

### Configuration frontend

Le frontend utilise OpenTelemetry pour instrumenter :

- Chargement de documents
- Requêtes HTTP (fetch, XMLHttpRequest)
- Interactions utilisateur (clicks, submits)

Les traces sont exportées vers Zipkin.

### Propagation de contexte

Un intercepteur Axios injecte automatiquement les headers de trace (`traceparent`) dans les requêtes HTTP pour maintenir la continuité des traces entre frontend et backend.

### Visualisation

1. Démarrer Zipkin
2. Utiliser l'application web
3. Ouvrir Zipkin UI pour voir les traces complètes

## API REST

### Utilisateurs

- `GET /api/users/{id}` - Obtenir un utilisateur
- `POST /api/users` - Créer un utilisateur

### Produits

- `GET /api/products` - Liste tous les produits
- `GET /api/products/{id}` - Obtenir un produit
- `POST /api/products` - Créer un produit
- `PUT /api/products/{id}` - Mettre à jour un produit
- `DELETE /api/products/{id}` - Supprimer un produit

### Profils

- `GET /api/profiles` - Liste tous les profils (résumé)
- `GET /api/profiles/{userId}` - Obtenir un profil détaillé
- `POST /api/profiles/generate` - Forcer la génération de profils

### Exemples

#### Créer un utilisateur

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "id": 1,
    "name": "Jean Dupont",
    "age": 30,
    "email": "jean@example.com",
    "password": "password123"
  }'
```

#### Créer un produit

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "id": 1,
    "name": "Champignon",
    "price": 15.50,
    "expirationDate": "2025-12-31"
  }'
```

#### Obtenir un profil

```bash
curl http://localhost:8080/api/profiles/1
```

## Fichiers générés

### Logs

- `logs/application.log` : Logs généraux de l'application
- `logs/user-operations.json` : Logs structurés JSON (une ligne par opération)
- `logs/user-profiling.log` : Logs spécifiques au profilage

### Profils

- `profiles/user-{id}-profile.json` : Profil JSON pour chaque utilisateur

### Traces

Les traces sont envoyées à Zipkin et peuvent être exportées depuis l'interface Zipkin.

## Dépannage

### Le backend ne démarre pas

- Vérifier que PostgreSQL est démarré
- Vérifier les credentials dans `application.properties`
- Vérifier que le port 8080 n'est pas utilisé

### Le frontend ne se connecte pas au backend

- Vérifier que le backend est démarré sur le port 8080
- Vérifier la configuration CORS dans `CorsConfig.java`

### Les profils ne sont pas générés

- Vérifier que `logs/user-operations.json` contient des données
- Vérifier les logs pour les erreurs
- Forcer la génération via l'API : `POST /api/profiles/generate`

### Les traces n'apparaissent pas dans Zipkin

- Vérifier que Zipkin est démarré
- Vérifier la console du navigateur pour les erreurs
- Vérifier l'endpoint dans `frontend/src/telemetry.js`

## Technologies utilisées

- **Backend** : Spring Boot, Spring Data JPA, Spring AOP, SLF4J, Logback, Jackson
- **Frontend** : React, Axios, OpenTelemetry
- **Base de données** : PostgreSQL
- **Observabilité** : OpenTelemetry, Zipkin
- **Build** : Maven, npm
