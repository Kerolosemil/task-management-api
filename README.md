# Task Management API

A RESTful Task Management API built with **Java 21, Spring Boot, Spring Security, JWT, and MySQL**.

This project provides secure task management functionality with user authentication, task ownership isolation, pagination, validation, and automated testing.

## Features

- User Registration and Login
- JWT-based Authentication
- Password Hashing using BCrypt
- Create, Read, Update, and Delete Tasks (CRUD)
- User-specific Task Management
- Task Ownership and Access Control
- Pagination and Sorting
- Request Validation
- Global Exception Handling
- Automated Unit, Controller, Repository, and Integration Tests

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming Language |
| Spring Boot 4.0.1 | Backend Framework |
| Spring Security | Authentication and Authorization |
| JWT | Token-based Authentication |
| Spring Data JPA | Database Operations |
| Hibernate | ORM |
| MySQL | Relational Database |
| Maven | Dependency Management |
| JUnit 5 | Testing |
| Mockito | Mocking |
| MockMvc | Controller and Integration Testing |

## Project Architecture

The application follows a layered architecture:

```text
src/main/java/com/kerolos/task_management_api/
├── config/
├── controller/
├── dto/
├── entity/
├── exception/
├── repository/
├── security/
└── service/
```

- **Controller:** Handles HTTP requests and responses.
- **Service:** Contains business logic.
- **Repository:** Handles database operations.
- **Entity:** Represents database entities.
- **DTO:** Transfers data between application layers.
- **Security:** Handles JWT authentication.
- **Config:** Contains application security configuration.
- **Exception:** Handles application errors.

## API Endpoints

### Authentication

| Method | Endpoint | Description | Expected Status |
|---|---|---|---|
| POST | `/api/auth/register` | Register a new user | 200 OK |
| POST | `/api/auth/login` | Login and receive JWT | 200 OK |

### Tasks

All task endpoints require a valid JWT token.

| Method | Endpoint | Description | Expected Status |
|---|---|---|---|
| GET | `/api/tasks` | Get authenticated user's tasks | 200 OK |
| GET | `/api/tasks/{id}` | Get a task by ID | 200 OK |
| POST | `/api/tasks` | Create a new task | 201 Created |
| PUT | `/api/tasks/{id}` | Update a task | 200 OK |
| DELETE | `/api/tasks/{id}` | Delete a task | 204 No Content |

### Pagination and Sorting

Example request:

```http
GET /api/tasks?page=0&size=5&sort=title,asc
```

## Authentication

The API uses JWT (JSON Web Tokens) to secure protected endpoints.

Authentication flow:

1. Register a new account.
2. Login using email and password.
3. Receive a JWT access token.
4. Include the token in protected requests.

Example authorization header:

```http
Authorization: Bearer YOUR_JWT_TOKEN
```

Each user can only access and manage their own tasks.

## Database Structure

The application uses MySQL with two main entities:

### User
- id
- username
- email
- password

### Task
- id
- title
- description
- completed
- user_id

Each task belongs to a specific user through a Many-to-One relationship.

## Getting Started

### Prerequisites

- Java 21
- MySQL
- Git

### 1. Clone the repository

```bash
git clone https://github.com/Kerolosemil/task-management-api.git
cd task-management-api
```

### 2. Create the database

```sql
CREATE DATABASE task_management;
```

### 3. Configure environment variables

Set the following environment variables before running the application:

```bash
export DB_PASSWORD="your_database_password"
export JWT_SECRET="your_base64_encoded_secret"
```

Never commit real passwords or JWT secrets to GitHub.

### 4. Run the application

```bash
./mvnw spring-boot:run
```

The API will be available at:

```text
http://localhost:8080
```

## Testing

The project includes automated tests covering:

- Service Layer Unit Tests
- Controller Tests
- Repository Tests
- Integration Tests
- Authentication Integration Tests
- Validation Integration Tests

Run all tests:

```bash
./mvnw clean test
```

The current test suite contains **21 automated tests**, all passing.

## Future Improvements

- React Dashboard
- User Interface for Login and Registration
- Kanban Board
- Task Analytics and Statistics
- API Documentation using Swagger / OpenAPI
- Docker Integration
- Cloud Deployment

## Author

**Kerolos Emil**

- GitHub: [Kerolosemil](https://github.com/Kerolosemil)
- LinkedIn: [Kerolos Emil](https://www.linkedin.com/in/kerolos-emil-4297273b5)

---

*Built as a Backend Development Portfolio Project.*