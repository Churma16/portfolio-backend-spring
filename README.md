# Java Spring Boot Portfolio API

A RESTful Web API built with Java 19, Spring Boot 3, Spring Data JPA, Hibernate, PostgreSQL, and Spring Security (JWT Authentication). Designed as part of a multi-backend portfolio architecture.

---

## Features

- **Layered Architecture**: Clean separation between Controllers, Services, Repositories, Entities, and DTOs.
- **RESTful Endpoints**: Full CRUD support for Projects, Categories, Tech Stacks, Tags, Profiles, Work Experiences, and Contact Messages.
- **Spring Data JPA & Hibernate**: Object-Relational Mapping (ORM) connecting directly to PostgreSQL.
- **Spring Security & JWT**: Stateless token-based authentication protecting write endpoints.
- **CORS Support**: Configured to seamlessly serve requests from the React frontend.

---

## Tech Stack

- **Language**: Java 19
- **Framework**: Spring Boot 3.2.3
- **Database**: PostgreSQL
- **ORM**: Spring Data JPA / Hibernate
- **Security**: Spring Security + JJWT (JSON Web Token)
- **Build Tool**: Gradle (with Gradle Wrapper)
- **Utilities**: Lombok

---

## Getting Started

### Prerequisites

- Java Development Kit (JDK 17 or higher)
- PostgreSQL database instance running locally or remotely

### Environment Configuration

Create or configure `src/main/resources/application.yml` or set environment variables:

```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/go_portfolio_db
    username: postgres
    password: root
```

### Running the Application

#### Option 1: Using Gradle Wrapper (Local Development)

```powershell
# Set JAVA_HOME (if necessary)
$env:JAVA_HOME="C:\Program Files\Java\jdk-19"

# Run Spring Boot server
.\run.ps1
# or
.\gradlew.bat bootRun --args='--spring.profiles.active=local'
```

The API will be available at `http://localhost:8080/api`.

#### Option 2: Using Docker Compose (Shared Network Ecosystem)

Make sure the shared network and PostgreSQL database from `go-portfolio-api` are running:

```powershell
# Start Spring Boot API and Nginx reverse proxy
docker compose up -d --build
```

- **Nginx Entrypoint**: `http://localhost:8003/api`
- **Container Name**: `java_portfolio` & `java_nginx`
- **Connected Network**: `go-portfolio-api_portfolio_network`

---

## API Endpoints

### Public Endpoints
- `GET /api/health` - Server health status
- `GET /api/projects` - Get all projects
- `GET /api/projects/{id_or_slug}` - Get project by ID or slug
- `GET /api/categories` - Get all categories
- `GET /api/tech-stacks` - Get all tech stacks
- `GET /api/tech-stack-categories` - Get all tech stack categories
- `GET /api/tags` - Get all tags
- `GET /api/profiles` - Get user profile
- `GET /api/work-experiences` - Get all work experiences
- `POST /api/messages` - Submit contact message
- `POST /api/login` - Authenticate and obtain JWT token

### Protected Endpoints (Requires `Authorization: Bearer <token>`)
- `POST /api/projects` - Create project
- `PUT /api/projects/{id}` - Update project
- `DELETE /api/projects/{id}` - Delete project
- `POST /api/categories` - Create category
- `PUT /api/categories/{id}` - Update category
- `DELETE /api/categories/{id}` - Delete category
- `POST /api/tech-stacks` - Create tech stack
- `PUT /api/tech-stacks/{id}` - Update tech stack
- `DELETE /api/tech-stacks/{id}` - Delete tech stack
- `POST /api/tags` - Create tag
- `PUT /api/tags/{id}` - Update tag
- `DELETE /api/tags/{id}` - Delete tag
- `POST /api/profiles` - Create profile
- `PUT /api/profiles/{id}` - Update profile
- `POST /api/work-experiences` - Create work experience
- `PUT /api/work-experiences/{id}` - Update work experience
- `DELETE /api/work-experiences/{id}` - Delete work experience
