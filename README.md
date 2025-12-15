# Todo API Spring Boot

A RESTful API for managing todos built with Spring Boot and MongoDB.

## ✅ Technologies

- Java 17
- Spring Boot 3.5.8
- Spring Data MongoDB
- Maven
- MongoDB (Docker)

## ✅ Prerequisites

- JDK 17 or higher
- Maven 3.6+
- Docker Desktop (for MongoDB)

## ✅ Setup and Run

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
```

### 4. Run Application

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

### 5. Run Tests

```bash
mvn test
```

## ✅ API Endpoints

### Create Todo

**POST** `/api/todos`

**Headers:**

- `User-Id: <user_id>`
- `Content-Type: application/json`

**Request Body:**

```json
{
  "title": "Learn Spring Boot"
}
```

**Response:** `201 Created`

```json
{
  "id": "507f1f77bcf86cd799439011",
  "title": "Learn Spring Boot",
  "completed": false,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

---

### Get All Todos

**GET** `/api/todos`

**Headers:**

- `User-Id: <user_id>`

**Response:** `200 OK`

```json
[
  {
    "id": "507f1f77bcf86cd799439011",
    "title": "Learn Spring Boot",
    "completed": false,
    "createdAt": "2024-01-15T10:30:00",
    "updatedAt": "2024-01-15T10:30:00"
  },
  {
    "id": "507f1f77bcf86cd799439012",
    "title": "Build REST API",
    "completed": true,
    "createdAt": "2024-01-15T11:00:00",
    "updatedAt": "2024-01-15T12:00:00"
  }
]
```

---

### Get Todo by ID

**GET** `/api/todos/{id}`

**Headers:**

- `User-Id: <user_id>`

**Response:** `200 OK`

```json
{
  "id": "507f1f77bcf86cd799439011",
  "title": "Learn Spring Boot",
  "completed": false,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

**Error Response:** `404 Not Found`

```json
{
  "message": "Todo not found with id: 507f1f77bcf86cd799439011"
}
```

---

### Update Todo

**PUT** `/api/todos/{id}`

**Headers:**

- `User-Id: <user_id>`
- `Content-Type: application/json`

**Request Body:**

```json
{
  "title": "Learn Spring Boot and MongoDB",
  "completed": true
}
```

**Response:** `200 OK`

```json
{
  "id": "507f1f77bcf86cd799439011",
  "title": "Learn Spring Boot and MongoDB",
  "completed": true,
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T14:00:00"
}
```

---

### Delete Todo

**DELETE** `/api/todos/{id}`

**Headers:**

- `User-Id: <user_id>`

**Response:** `204 No Content`

---

## ✅ Business Rules

- Users can create up to 10 todos maximum
- Todo titles must be unique per user
- Todo titles are required (1-200 characters)
- Users can only access their own todos

## ✅ Project Structure

```
src/main/java/com/example/todoapi/
├── TodoApiApplication.java          # Main application class
├── config/
│   └── MongoConfig.java            # MongoDB configuration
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

## ✅ License

MIT License

### ⭐ Bonus: Flow การทำงานของ Request/Response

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