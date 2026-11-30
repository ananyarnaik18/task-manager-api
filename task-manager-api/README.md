# Task Management REST API

A backend application built with **Java 17 and Spring Boot 3** (in-memory storage, no database required) that exposes REST APIs for managing tasks, with CRUD operations, status workflow rules, validation, pagination and Swagger documentation.

## Features
- Full CRUD for tasks
- Task status management: `TODO -> IN_PROGRESS -> COMPLETED` with enforced transition rules
- In-memory persistence using a thread-safe `ConcurrentHashMap` (data resets on restart)
- Filter by status, search by title, pagination and sorting
- Bean validation and a global exception handler with consistent JSON errors
- Layered architecture: Controller -> Service -> Repository
- Swagger UI for interactive API docs

## Project Structure
```
src/main/java/com/example/taskmanager
├── controller   # REST endpoints
├── service      # business logic + status rules
├── repository   # thread-safe in-memory store (ConcurrentHashMap)
├── model        # Task model, TaskStatus enum
├── dto          # request/response objects
└── exception    # custom exceptions + global handler
```

## Prerequisites
- JDK 17+
- Maven 3.8+

## Run
```bash
mvn spring-boot:run
```
Swagger UI: http://localhost:8080/swagger-ui.html

## API Endpoints
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/tasks` | Create a task |
| GET | `/api/tasks` | List tasks (`?status=TODO&keyword=bug&page=0&size=10`) |
| GET | `/api/tasks/{id}` | Get one task |
| PUT | `/api/tasks/{id}` | Update task details |
| PATCH | `/api/tasks/{id}/status` | Change status |
| DELETE | `/api/tasks/{id}` | Delete a task |

## Sample Requests
Create:
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title":"Write report","description":"Quarterly report","dueDate":"2026-12-15"}'
```

Change status:
```bash
curl -X PATCH http://localhost:8080/api/tasks/1/status \
  -H "Content-Type: application/json" \
  -d '{"status":"IN_PROGRESS"}'
```

An invalid move (e.g. `TODO -> COMPLETED`) returns `409 Conflict`.

## HTTP Status Codes
`201` created, `200` OK, `204` deleted, `400` validation error, `404` not found, `409` invalid status transition.
