# Nails Management System

A Spring Boot backend for managing nail salon operations, including authentication, customer flow, appointments, services, employee assignments, checkout, and POS-related data.

## What this project does

This project provides REST APIs for a nail salon management workflow:

- User authentication with JWT token issuance
- Customer management (create/update/check-in/search)
- Employee management
- Service catalog management
- Appointment scheduling and lookup
- Service assignment between customers and employees
- Checkout/payment processing and error logging
- Initial/reload endpoints for POS screens

In short, it acts as the backend system that powers day-to-day salon operations and POS data synchronization.

## Tech stack

- Java 17
- Spring Boot 3
- Spring Data JPA
- Spring Security OAuth2 Resource Server (JWT)
- MySQL
- Maven

## Project structure (high level)

- `src/main/java/com/nms/nailssystem/web` – REST controllers
- `src/main/java/com/nms/nailssystem/service` – business services
- `src/main/java/com/nms/nailssystem/repository` – JPA repositories
- `src/main/java/com/nms/nailssystem/domain` – entities/domain models
- `src/main/java/com/nms/nailssystem/configuration` – security and exception handling
- `src/main/resources` – app configuration and resources

## Prerequisites

- JDK 17+
- Maven (or use the included wrapper `./mvnw`)
- MySQL server

## Configuration

Current DB and JWT settings are read from `src/main/resources/application.properties`.

Recommended for GitHub/public repos:

1. Keep only non-sensitive defaults in `application.properties`
2. Put secrets in a local file such as `application-local.properties`
3. Run with `--spring.profiles.active=local`

> Note: `.gitignore` is set to ignore `application-*.properties`, `app.key`, and `app.pub` so local secrets/keys are not committed.

## Run locally

Using Maven wrapper:

```bash
./mvnw spring-boot:run
```

Or build and run jar:

```bash
./mvnw clean package
java -jar target/NailsManagementSystem-0.0.1-SNAPSHOT.jar
```

## API overview

Base API prefix for POS endpoints:

- `/api/v1`

Key endpoints include:

- `POST /authenticate` – login and receive JWT token
- `GET /api/v1/initialData`
- `GET /api/v1/reload`
- CRUD for customers, employees, services, appointments
- Checkout: `POST /api/v1/customers/{id}/checkout`

## Testing

```bash
./mvnw test
```

## License

Add your preferred license here (for example, MIT).
