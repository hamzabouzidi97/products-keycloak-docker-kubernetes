# E-Commerce Microservices Platform with Keycloak IAM

A production-ready e-commerce application built with Spring Boot Maven multi-module architecture, secured with Keycloak, and containerized with Docker. This project demonstrates enterprise-level authentication, authorization, and modular microservices patterns.

![Java](https://img.shields.io/badge/Java-17+-orange?style=flat&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green?style=flat&logo=springboot)
![Keycloak](https://img.shields.io/badge/Keycloak-26.0.5-blue?style=flat&logo=keycloak)
![Docker](https://img.shields.io/badge/Docker-Ready-blue?style=flat&logo=docker)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue?style=flat&logo=postgresql)
![Maven](https://img.shields.io/badge/Maven-Multi--Module-red?style=flat&logo=apachemaven)

## 🏗️ Architecture Overview

This project uses a **Maven multi-module structure** with shared dependencies and a modular monorepo approach.
```
┌─────────────────────────────────────────────────────────────┐
│                   ecommerce-platform (root)                  │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │  common/              (Shared Module)              │    │
│  │  - Shared DTOs, utilities, configurations          │    │
│  └────────────────────────────────────────────────────┘    │
│                           ▲                                  │
│                           │ (depends on)                     │
│         ┌─────────────────┴─────────────────┐              │
│         │                                     │              │
│  ┌──────▼──────┐                     ┌──────▼──────┐       │
│  │ iam/        │                     │ core/       │       │
│  │ (IAM        │                     │ (Core       │       │
│  │ Service)    │────────────────────►│ Service)    │       │
│  │ Port: 8081  │   (communicates)    │ Port: 8082  │       │
│  └─────────────┘                     └─────────────┘       │
│         │                                     │              │
└─────────┼─────────────────────────────────────┼─────────────┘
          │                                     │
          ▼                                     ▼
    ┌──────────────┐                    ┌──────────────┐
    │ PostgreSQL   │                    │ PostgreSQL   │
    │ Core DB      │                    │ (shared)     │
    │ Port: 5432   │                    │              │
    └──────────────┘                    └──────────────┘
          ▲
          │
    ┌─────▼──────┐
    │ Keycloak   │
    │ (Auth)     │
    │ Port: 8180 │
    └────────────┘
          ▲
          │
    ┌─────▼────────────┐
    │ PostgreSQL       │
    │ Keycloak DB      │
    │ Port: 5433       │
    └──────────────────┘
```

### Module Responsibilities

| Module | Purpose | Dependencies |
|--------|---------|--------------|
| **common** | Shared code, DTOs, utilities, common configurations | None (base module) |
| **iam** | Identity & Access Management, user authentication | common |
| **core** | Business logic, product management, orders | common, iam |

## 🚀 Features

- **Maven Multi-Module Structure**: Organized codebase with shared dependencies
- **Microservices Architecture**: Decoupled services with clear separation of concerns
- **Keycloak Integration**: Enterprise-grade Identity and Access Management
- **OAuth 2.0 & OpenID Connect**: Industry-standard authentication protocols
- **Spring Boot**: Modern Java framework for microservices
- **PostgreSQL**: Reliable relational database for each service
- **Docker Compose**: One-command deployment of entire stack
- **Health Checks**: Automated service health monitoring
- **Service Discovery**: Inter-service communication patterns

## 🛠️ Technology Stack

### Backend
- **Java 17+** - Core programming language
- **Spring Boot 3.x** - Application framework
- **Spring Security** - Security framework with OAuth2 resource server
- **Spring Data JPA** - Database access layer
- **Maven Multi-Module** - Project structure and dependency management
- **PostgreSQL 15** - Relational database

### Infrastructure
- **Keycloak 26.0.5** - Identity and Access Management
- **Docker & Docker Compose** - Containerization
- **Maven Wrapper** - Consistent Maven version across environments

## 📋 Prerequisites

- Docker Desktop 4.0+ (or Docker Engine + Docker Compose)
- Java 17 or higher (for local development)
- Maven 3.8+ (or use included Maven wrapper)
- 4GB+ RAM available for Docker

## 🔧 Getting Started

### 1. Clone the Repository
```bash
git clone https://github.com/hamzabouzidi97/products-keycloak-docker-kubernetes.git
cd products-keycloak-docker-kubernetes
```

### 2. Configure Environment Variables

Create a `.env` file in the project root:
```bash
cp .env.example .env
```

Edit `.env` with your passwords:
```bash
# PostgreSQL Passwords
POSTGRES_CORE_PASSWORD=your_secure_core_password
POSTGRES_KEYCLOAK_PASSWORD=your_secure_keycloak_password

# Keycloak Admin Credentials
KEYCLOAK_ADMIN_PASSWORD=your_secure_admin_password

# Keycloak Client Secret (generate after Keycloak setup)
KEYCLOAK_ADMIN_CLIENT_SECRET=your_client_secret
```

**⚠️ Important**: Never commit the `.env` file. Use `.env.example` as a template.

### 3. Start the Application
```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Check service status
docker-compose ps
```

### 4. Access the Services

| Service | URL | Credentials |
|---------|-----|-------------|
| Keycloak Admin Console | http://localhost:8180 | admin / (from .env) |
| IAM Service | http://localhost:8081/iam | - |
| Core Service | http://localhost:8082/core | - |
| PostgreSQL (Core) | localhost:5432 | core_user / (from .env) |
| PostgreSQL (Keycloak) | localhost:5433 | keycloak_user / (from .env) |

## 🔐 Keycloak Configuration

### Initial Setup

1. Access Keycloak Admin Console: http://localhost:8180
2. Login with admin credentials from `.env`
3. Create a new realm (e.g., `ecommerce`)
4. Create clients for each microservice
5. Configure roles and users

### Client Configuration Example

**IAM Service Client:**
- Client ID: `iam-service`
- Client Protocol: `openid-connect`
- Access Type: `confidential`
- Valid Redirect URIs: `http://localhost:8081/*`
- Service Accounts Enabled: `ON`

**Core Service Client:**
- Client ID: `core-service`
- Client Protocol: `openid-connect`
- Access Type: `bearer-only`

### Generate Client Secret

1. Go to Clients → iam-service → Credentials
2. Copy the client secret
3. Add to `.env` file as `KEYCLOAK_ADMIN_CLIENT_SECRET`
4. Restart the services: `docker-compose restart`

## 🏃 Local Development

### Build All Modules
```bash
# From root directory - builds all modules
mvn clean install

# Or use Maven wrapper (no Maven installation required)
./mvnw clean install  # Unix/Mac
mvnw.cmd clean install  # Windows

# Build specific module
cd iam
./mvnw clean package
```

### Module Build Order

Maven automatically builds in dependency order:
1. `common` (no dependencies)
2. `iam` (depends on common)
3. `core` (depends on common, iam)

### Run Services Locally (without Docker)

1. Start infrastructure (PostgreSQL and Keycloak):
```bash
docker-compose up postgres-core postgres-keycloak keycloak
```

2. Run each module separately:
```bash
# Terminal 1 - IAM Service
cd iam
./mvnw spring-boot:run -Dspring-boot.run.profiles=local

# Terminal 2 - Core Service
cd core
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```



## 📊 Health Checks & Monitoring

### Health Endpoints

- IAM Service: http://localhost:8081/iam/actuator/health
- Core Service: http://localhost:8082/core/actuator/health

### Check Service Health
```bash
# Check all services
docker-compose ps

# Check specific service logs
docker-compose logs iam-service
docker-compose logs core-service

# Follow logs in real-time
docker-compose logs -f iam-service
```

## 🔄 Service Dependencies

The services start in the following order:
1. PostgreSQL databases (core & keycloak)
2. Keycloak (waits for keycloak-db health check)
3. IAM Service (waits for core-db health check & keycloak start)
4. Core Service (waits for keycloak start & iam-service health check)

## 🛑 Stopping the Application
```bash
# Stop all services
docker-compose down

# Stop and remove volumes (deletes all data)
docker-compose down -v

# Stop specific service
docker-compose stop iam-service
```

## 📁 Project Structure
```
ecommerce-platform/                 # Root Maven project
│
├── common/                         # Shared module
│   ├── src/
│   │   └── main/java/
│   │       └── com/ecommerce/common/
│   │           ├── dto/            # Shared DTOs
│   │           ├── exception/      # Common exceptions
│   │           ├── util/           # Utility classes
│   │           └── config/         # Shared configurations
│   ├── pom.xml                     # Common module POM
│   ├── mvnw                        # Maven wrapper (Unix)
│   └── mvnw.cmd                    # Maven wrapper (Windows)
│
├── iam/                            # IAM Service module
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/ecommerce/iam/
│   │       │       ├── controller/
│   │       │       ├── service/
│   │       │       ├── repository/
│   │       │       ├── entity/
│   │       │       └── config/
│   │       └── resources/
│   │           ├── application.yml
│   │           ├── application-docker.yml
│   │           └── application-local.yml
│   ├── Dockerfile
│   ├── pom.xml                     # IAM module POM
│   ├── mvnw
│   └── mvnw.cmd
│
├── core/                           # Core Service module
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/ecommerce/core/
│   │       │       ├── controller/
│   │       │       ├── service/
│   │       │       ├── repository/
│   │       │       ├── entity/
│   │       │       └── config/
│   │       └── resources/
│   │           ├── application.yml
│   │           ├── application-docker.yml
│   │           └── application-local.yml
│   ├── Dockerfile
│   ├── pom.xml                     # Core module POM
│   ├── mvnw
│   └── mvnw.cmd
│
├── .idea/                          # IntelliJ IDEA settings (ignored)
├── .mvn/                           # Maven wrapper files
├── docker-compose.yaml             # Docker orchestration
├── pom.xml                         # Root/parent POM
├── mvnw                            # Root Maven wrapper (Unix)
├── mvnw.cmd                        # Root Maven wrapper (Windows)
├── .env                            # Environment variables (ignored)
├── .env.example                    # Environment template
├── .gitignore                      # Git ignore rules
├── .gitattributes                  # Git line endings config
├── HELP.md                         # Spring Boot help
└── README.md                       # This file
```

### Maven Multi-Module Configuration

The root `pom.xml` defines:
```xml
<modules>
    <module>common</module>
    <module>iam</module>
    <module>core</module>
</modules>
```

**Benefits of this structure:**
- ✅ Shared dependencies managed in root POM
- ✅ Common code reused across modules
- ✅ Single repository, easier version control
- ✅ Build all modules with one command
- ✅ Clear module boundaries and dependencies



## 🐛 Troubleshooting

### Common Issues

**Issue**: Services fail to start
```bash
# Check logs
docker-compose logs

# Restart specific service
docker-compose restart iam-service
```

**Issue**: Port already in use
```bash
# Check what's using the port (example for 8180)
# Linux/Mac:
lsof -i :8180

# Windows:
netstat -ano | findstr :8180

# Stop the conflicting process or change ports in docker-compose.yaml
```

**Issue**: Database connection failed
```bash
# Wait for database health check
docker-compose logs postgres-core

# Manually check database
docker exec -it ecommerce-core-db psql -U core_user -d core_db
```

**Issue**: Maven build fails
```bash
# Clean and rebuild
mvn clean install -U

# Skip tests if needed
mvn clean install -DskipTests
```


## 👤 Author

**Hamza Bouzidi**
- GitHub: [@hamzabouzidi97](https://github.com/hamzabouzidi97)
- LinkedIn: [Hamza Bouzidi](https://www.linkedin.com/in/hamza-bouzidi-pro/)
- Location: Casablanca, Morocco
- Role: Fullstack Developer (Java Spring Boot & Angular)
