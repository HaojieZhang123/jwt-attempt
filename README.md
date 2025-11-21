# Manga Management API and Web Backoffice

A Spring Boot REST API for managing a simple manga catalog with JWT authentication, refresh tokens, and role-based authorization.

This application also includes a **Web Backoffice** for managing data via a browser interface.

This application is built with Spring Boot 3.2.5 and uses Java 17.
This is a continuation of a simpler version of this application, containing only basic security features, which can be found [here](https://github.com/HaojieZhang123/manga-backend.git).

## Overview

This application exposes a REST API to manage manga, authors, genres, and status. It uses JWTs for stateless authentication and persistent refresh tokens for session continuation. Passwords are encoded with BCrypt.

The API follows these basic rules:

- **Access tokens**: short-lived JWT (sent in `Authorization: Bearer <token>` header).
- **Refresh tokens**: long-lived, stored server-side and rotated on use.
- **Role-based access**: `ROLE_USER`, `ROLE_MODERATOR`, `ROLE_ADMIN`.

## Architecture

Tech Stack:

- Spring Boot 3.2.5
- Java 17
- MySQL
- JWT
- Thymeleaf
- Spring Security
- Spring Data JPA
- H2 Database (for testing)

Layers:

Each entity has its own:

- Controller (REST API + Web Backoffice via Thymeleaf)
- Service
- Repository (JPA)
- DTO (Data Transfer Object)

## Build & Run

### Requirements

- Java 17+
- Maven (or use the included `./mvnw` wrapper)

### Run Tests

```bash
./mvnw clean test
```

### Run Application

```bash
./mvnw spring-boot:run
```

Configuration is read from `src/main/resources/application.properties` and `env.properties`.

## Web Backoffice

The application provides a web interface for managing the catalog.

- **URL**: `http://localhost:8080/manga`
- **Login**: `http://localhost:8080/login`
- **Features**:
  - **View List**: Available to all authenticated users (`ROLE_USER`, `ROLE_MODERATOR`, `ROLE_ADMIN`).
  - **Create/Edit**: Available to `ROLE_MODERATOR` and `ROLE_ADMIN`.
  - **Delete**: Available to `ROLE_ADMIN` only.

## API Endpoints

### Authentication (`/api/auth`)

| Method | Endpoint             | Description                                       |
| :----- | :------------------- | :------------------------------------------------ |
| POST   | `/api/auth/register` | Create a new user.                                |
| POST   | `/api/auth/login`    | Authenticate user. Returns JWT and Refresh Token. |
| POST   | `/api/auth/refresh`  | Rotate refresh token and get a new access token.  |
| POST   | `/api/auth/logout`   | Invalidate/delete refresh token(s).               |

### Resources

### Public API

- `GET /api/manga`: List all manga
- `GET /api/authors`: List all authors
- `GET /api/genres`: List all genres
- `GET /api/status`: List all statuses

### Back Office (Admin Panel)

Access via browser at `/admin`

- `/admin/login`: Admin Login
- `/admin/manga`: Manage Manga
- `/admin/authors`: Manage Authors
- `/admin/genres`: Manage Genres
- `/admin/status`: Manage Statuses

### Authentication

- `POST /api/auth/signin`: Login
- `POST /api/auth/signup`: Register
- `POST /api/auth/refresh`: Rotate refresh token and get a new access token.
- `POST /api/auth/logout`: Invalidate/delete refresh token(s).

### Request & Response Payloads

#### DTOs and validation

DTOs (Data Transfer Objects) are used in all POST and PUT operations to:

- Simplify request payloads
- Avoid exposing internal data
- Ensure clean and secure data transfer
- Validate data before persisting it to the database

#### Authentication

- **POST /api/auth/register**

  - Request: `{ "email": "user@example.com", "username": "jdoe", "password": "password123", "role": "ROLE_USER" }`
  - Response: `ApiResponse` { success: boolean, message: string }

- **POST /api/auth/login**

  - Request: `{ "username": "jdoe", "password": "password123" }`
  - Response: `AuthResponse` { `jwtToken`, `refreshToken`, `username`, `role`, `expiresIn` }

- **POST /api/auth/refresh**

  - Request: `{ "refreshToken": "uuid-string" }`
  - Response: `AuthResponse` { `jwtToken`, `refreshToken`, `expiresIn` }

- **POST /api/auth/logout**
  - Request: `{ "refreshToken": "uuid-string" }`
  - Response: `ApiResponse`

#### Resources (Manga, Authors, Genres, Status)

- **POST /api/manga**

  - Request: `MangaDTO` { `title`, `description`, `releaseDate` (YYYY-MM-DD), `authorIds` [], `genreIds` [], `coverImage`, `statusId` }
  - Response: `Manga` entity (JSON)

- **PUT /api/manga/{id}**

  - Same payload as POST.

- **GET /api/manga**
  - Response: List of `Manga` entities.

## Roles & Permissions

The application enforces permissions consistently across both the API and the Web Backoffice:

- **ROLE_USER**: Read-only access.
- **ROLE_MODERATOR**: Read and Write (Create/Update) access.
- **ROLE_ADMIN**: Full access (Read, Write, Delete).

## Testing

- Unit/integration tests are available under `src/test/java`.
- Run all tests with `./mvnw test`.
