# 📄 DocPlatform - Plateforme de Gestion de Documents

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0.0-blue.svg)](https://spring.io/projects/spring-cloud)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://www.docker.com/)

> Plateforme de gestion et partage de documents basée sur une architecture **microservices** avec Spring Boot, Spring Cloud (Eureka, Gateway), et PostgreSQL.

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        CLIENTS                                   │
│              (Web App, Mobile App, API Clients)                  │
└─────────────────────────────┬───────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      API GATEWAY (:8080)                         │
│         Routing │ JWT Auth │ Rate Limiting │ CORS               │
└─────────────────────────────┬───────────────────────────────────┘
                              │
         ┌────────────────────┼────────────────────┐
         │                    │                    │
         ▼                    ▼                    ▼
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│  USER SERVICE   │  │ DOCUMENT SERVICE│  │  SHARE SERVICE  │
│    (:8082)      │  │    (:8083)      │  │    (:8085)      │
├─────────────────┤  ├─────────────────┤  ├─────────────────┤
│ • CRUD Users    │  │ • CRUD Documents│  │ • Permissions   │
│ • Email unique  │  │ • Versioning    │  │ • Feign Clients │
│ • Validation    │  │ • Search        │  │ • Access Check  │
└────────┬────────┘  └────────┬────────┘  └────────┬────────┘
         │                    │                    │
         ▼                    ▼                    ▼
┌─────────────────┐  ┌─────────────────┐  ┌─────────────────┐
│   PostgreSQL    │  │   PostgreSQL    │  │   PostgreSQL    │
│  (users DB)     │  │ (documents DB)  │  │  (shares DB)    │
└─────────────────┘  └─────────────────┘  └─────────────────┘

                    ┌─────────────────────┐
                    │   EUREKA SERVER     │
                    │      (:8761)        │
                    │  Service Discovery  │
                    └─────────────────────┘
```

---

## 📋 Prérequis

| Outil | Version | Description |
|-------|---------|-------------|
| **Java** | 17+ | JDK (Eclipse Temurin recommandé) |
| **Maven** | 3.9+ | Build tool |
| **Docker** | 24+ | Containerisation |
| **Docker Compose** | 2.20+ | Orchestration |
| **PostgreSQL** | 16+ | Base de données (ou via Docker) |

> [!WARNING]
> **Utilisateurs Windows :** Assurez-vous que le chemin de votre projet **NE CONTIENT PAS d'espaces ni d'accents** (ex: `C:\Users\Nom\Système` ❌ -> `C:\Projects\Systeme` ✅). Docker Desktop a des problèmes connus avec les caractères spéciaux dans les chemins de fichiers.

---

## 🚀 Démarrage Rapide (Step-by-Step)

### ✅ Étape 1: Prérequis
Assurez-vous d'avoir installé :
- **Docker Desktop** (avec Docker Compose)
- **Node.js 18+** (pour le frontend)
- **Git**

### ✅ Étape 2: Cloner et Préparer

```bash
# Cloner le projet dans un dossier SANS accents ni espaces
git clone <repository-url>
cd Système_de_gestion_de_documents

# Copier le fichier d'environnement
copy .env.example .env
```

> ⚠️ **Windows uniquement** : Si votre chemin contient des accents, copiez le projet :
> ```powershell
> mkdir C:\DocPlatform
> cp -r * C:\DocPlatform\
> cd C:\DocPlatform
> ```

### ✅ Étape 3: Démarrer le Backend (Docker)

**Windows uniquement** :
$env:DOCKER_BUILDKIT=0; docker-compose up --build

```bash
# Construire et lancer tous les microservices
docker-compose up --build

# Ou en arrière-plan
docker-compose up -d --build


⏱️ **Attendre ~3-5 minutes** que tous les services démarrent.

### ✅ Étape 4: Vérifier les Services

```bash
# Voir le statut de tous les containers
docker-compose ps
```

Tous les services doivent être **Up (healthy)**.

| Service | URL | Status attendu |
|---------|-----|----------------|
| Eureka | http://localhost:8761 | Dashboard visible |
| Gateway | http://localhost:8080/actuator/health | `{"status":"UP"}` |
| API | http://localhost:8080/doc-platform/users | JSON réponse |

### ✅ Étape 5: Démarrer le Frontend

```bash
# Dans un nouveau terminal
# Aller dans le dossier frontend original
cd C:\Users\Dell\OneDrive\Desktop\Système_de_gestion_de_documents\frontend

# Installer les dépendances
npm install

# Lancer le serveur de développement
npm run dev
```

### ✅ Étape 6: Accéder à l'Application

| Interface | URL |
|-----------|-----|
| 🌐 **Frontend** | http://localhost:3000 |
| 📊 **Eureka Dashboard** | http://localhost:8761 (admin/admin) |
| 📚 **Swagger API** | http://localhost:8080/doc-platform/swagger-ui.html |

### 🛑 Arrêter les Services

```bash
# Arrêter tous les containers Docker
docker-compose down

# Arrêter et supprimer les volumes (reset DB)
docker-compose down -v
```

---


## 📡 Services & Ports

| Service | Port | URL | Description |
|---------|------|-----|-------------|
| **Eureka Server** | 8761 | http://localhost:8761 | Dashboard Service Discovery |
| **API Gateway** | 8080 | http://localhost:8080 | Point d'entrée unique |
| **User Service** | 8082 | http://localhost:8082 | Gestion utilisateurs |
| **Document Service** | 8083 | http://localhost:8083 | Gestion documents |
| **Share Service** | 8085 | http://localhost:8085 | Gestion partages |

### Bases de données (Docker)
| Service | Port | Database |
|---------|------|----------|
| PostgreSQL Users | 5433 | `docplatform_users` |
| PostgreSQL Documents | 5434 | `docplatform_documents` |
| PostgreSQL Shares | 5435 | `docplatform_shares` |
| Redis | 6379 | Cache & Rate Limiting |

---

## 🔗 Endpoints API

### Via API Gateway (recommandé)

Base URL: `http://localhost:8080/doc-platform`

#### 👤 Users
```http
POST   /doc-platform/users              # Créer utilisateur
GET    /doc-platform/users              # Lister (pagination)
GET    /doc-platform/users/{id}         # Récupérer par ID
GET    /doc-platform/users/email/{email}# Récupérer par email
PUT    /doc-platform/users/{id}         # Mettre à jour
DELETE /doc-platform/users/{id}         # Supprimer
GET    /doc-platform/users/check-email  # Vérifier disponibilité email
```

#### 📄 Documents
```http
POST   /doc-platform/documents          # Créer document
GET    /doc-platform/documents          # Lister (pagination)
GET    /doc-platform/documents/{id}     # Récupérer par ID
GET    /doc-platform/documents/search   # Rechercher par titre
PUT    /doc-platform/documents/{id}     # Mettre à jour
DELETE /doc-platform/documents/{id}     # Supprimer (soft)
```

#### 🔗 Shares
```http
POST   /doc-platform/shares             # Créer partage
GET    /doc-platform/shares/check-access# ⭐ Vérifier accès
GET    /doc-platform/shares/has-access  # Accès simple (bool)
GET    /doc-platform/shares/document/{id}# Partages d'un document
GET    /doc-platform/shares/user/{id}   # Documents partagés avec user
PATCH  /doc-platform/shares/{id}/permission # Modifier permission
DELETE /doc-platform/shares/{id}        # Révoquer partage
```

### 📚 Documentation Swagger

| Service | Swagger UI |
|---------|------------|
| Gateway (Agrégé) | http://localhost:8080/doc-platform/swagger-ui.html |
| User Service | http://localhost:8082/swagger-ui.html |
| Document Service | http://localhost:8083/swagger-ui.html |
| Share Service | http://localhost:8085/swagger-ui.html |

---

## 🔒 Sécurité

### Authentification JWT

L'API Gateway valide les tokens JWT pour toutes les requêtes sauf:
- `/doc-platform/auth/login`
- `/doc-platform/auth/register`
- `/actuator/health`

**Header requis:**
```http
Authorization: Bearer <votre-token-jwt>
```

### Endpoints Publics
```
POST /doc-platform/auth/login
POST /doc-platform/auth/register
GET  /actuator/health
GET  /doc-platform/swagger-ui.html
```

---

## 📊 Monitoring

### Health Checks
```bash
# Gateway
curl http://localhost:8080/actuator/health

# Eureka
curl http://localhost:8761/actuator/health

# Services individuels
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8085/actuator/health
```

### Eureka Dashboard
Accéder à http://localhost:8761 pour voir tous les services enregistrés.

**Credentials par défaut:**
- Username: `admin`
- Password: `admin`

---

## 🧪 Tests

### Lancer les tests unitaires
```bash
mvn test
```

### Lancer les tests d'intégration
```bash
mvn verify
```

### Couverture de code
```bash
mvn jacoco:report
# Rapport: target/site/jacoco/index.html
```

---

## 📁 Structure du Projet

```
Système_de_gestion_de_documents/
├── 📄 pom.xml                    # Parent POM
├── 📄 docker-compose.yml         # Orchestration Docker
├── 📄 .env.example               # Variables d'environnement
├── 📄 README.md                  # Ce fichier
├── 📄 QUALITY_CHECKLIST.md       # Checklist qualité
│
├── 📁 eureka-server/             # Service Discovery
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│
├── 📁 api-gateway/               # API Gateway
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│
├── 📁 user-service/              # Gestion utilisateurs
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│
├── 📁 document-service/          # Gestion documents
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│
└── 📁 share-service/             # Gestion partages
    ├── pom.xml
    ├── Dockerfile
    └── src/
```

---

## 🛠️ Technologies Utilisées

| Catégorie | Technologies |
|-----------|-------------|
| **Backend** | Java 17, Spring Boot 3.2, Spring Cloud 2023.0 |
| **Service Discovery** | Netflix Eureka |
| **API Gateway** | Spring Cloud Gateway |
| **Communication** | OpenFeign, Resilience4j |
| **Base de données** | PostgreSQL 16 |
| **Cache** | Redis 7 |
| **Documentation** | SpringDoc OpenAPI 2.3 |
| **Build** | Maven 3.9 |
| **Containerisation** | Docker, Docker Compose |

---

## 👥 Auteurs

- **Équipe DocPlatform** - Développement Initial

---

## 📝 Licence

Ce projet est sous licence MIT. Voir le fichier [LICENSE](LICENSE) pour plus de détails.

---

## 🎯 Roadmap

- [ ] Intégration Kafka pour événements
- [ ] Service de notifications
- [ ] Stockage S3/MinIO
- [ ] Recherche Elasticsearch
- [ ] Kubernetes deployment
- [ ] CI/CD Pipeline (GitHub Actions)
