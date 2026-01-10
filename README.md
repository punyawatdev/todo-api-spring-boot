# Todo API Spring Boot

A RESTful API for managing todos built with Spring Boot and MongoDB.

## Technologies

- Java 17
- Spring Boot 3.5.8
- Spring Data MongoDB
- Swagger/OpenAPI 3.0
- Maven
- MongoDB (Docker)

## Prerequisites

- JDK 17 or higher
- Maven 3.6+
- Docker Desktop (for MongoDB)

## Setup and Run

### 1. Start MongoDB

```bash
docker run -d -p 27017:27017 --name mongodb mongo:latest
```

### 2. Clone Repository

```bash
git clone <repository-url>
cd todo-api-spring-boot
```

### 3. Configure Application

Edit `src/main/resources/application.properties`:

```properties
server.port=8080
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27017
spring.data.mongodb.database=todo_db
# Swagger/OpenAPI
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
```

### 4. Run Application

```bash
mvn spring-boot:run
or
./mvnw spring-boot:run
```

The API will be available at:

- API Base URL: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- API Docs (JSON): http://localhost:8080/api-docs

### 5. Run Tests

```bash
mvn test
or
./mvnw test
```

## API Endpoints

> **Note:** You can explore and test all endpoints interactively at `http://localhost:8080/swagger-ui.html`

| Method | Endpoint          | Description       |
|--------|-------------------|-------------------|
| POST   | `/auth/register`  | Register user     |
| POST   | `/auth/login`     | Login user        |
| GET    | `/api/todos`      | List all todos    |
| POST   | `/api/todos`      | Create a new todo |
| GET    | `/api/todos/{id}` | Get a todo by ID  |
| PATCH  | `/api/todos/{id}` | Update a todo     |
| DELETE | `/api/todos/{id}` | Delete a todo     |

## Project Structure

```
src/main/java/com/example/todoapi/
├── TodoApiApplication.java          # Main application class
├── config/
│   └── MongoConfig.java            # MongoDB configuration
│   └── SwaggerConfig.java          # Swagger/OpenAPI configuration
├── controllers/
│   └── TodoController.java         # REST endpoints
├── services/
│   ├── TodoService.java            # Service interface
│   └── TodoServiceImpl.java        # Business logic
├── repositories/
│   └── TodoRepository.java         # Data access layer
├── models/
│   └── Todo.java                   # Entity/Document
├── dtos/
│   ├── CreateTodoRequest.java      # Request DTO
│   ├── UpdateTodoRequest.java      # Request DTO
│   └── TodoResponse.java           # Response DTO
└── exceptions/
    ├── TodoNotFoundException.java   # Custom exception
    └── GlobalExceptionHandler.java  # Exception handler

src/test/java/com/example/todoapi/
├── services/
│   └── TodoServiceImplTest.java    # Service unit tests
└── controllers/
    └── TodoControllerTest.java     # Controller unit tests
```

## License

MIT License

### ⭐ Flow การทำงานของ Request/Response

```
Client Request
      ↓
[Controller] - รับ HTTP, validate format
      ↓
   (DTO) - แปลง Request → ข้อมูลที่ต้องการ
      ↓
[Service] - Business Logic (check limit, ownership, etc.)
      ↓
[Repository] - เก็บ-ดึงข้อมูล database
      ↓
   (Model/Entity) - ตาราง database
      ↓
[Service] - ได้ Model กลับมา
      ↓
   (DTO) - แปลง Model → Response
      ↓
[Controller] - ส่ง HTTP Response
      ↓
Client Response
```