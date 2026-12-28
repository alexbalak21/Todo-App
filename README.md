# Todo REST API (Spring Boot + JWT + MariaDB)

A lightweight, stateless Todo REST API built with **Spring Boot**, **Spring Security (JWT)**, **Spring Data JPA**, and **MariaDB**, tuned to run reliably within a **256 MB RAM** cloud environment (such as alwaysdata).

---

## Tech Stack
* **Java 25** & **Spring Boot 4.x**
* **Spring Security** + **JJWT (0.12.6)** for stateless JWT authentication
* **Spring Data JPA (Hibernate)** + **MariaDB**
* **Maven**

---

## Project Structure
```text
src/main/java/app/todo/
├── controller/
│   ├── AuthController.java      # User registration & login (/api/auth)
│   ├── HemeController.java      # Health / root endpoint (/)
│   └── TodoController.java      # User-scoped Todo CRUD (/api/todos)
├── dto/
│   └── TodoDtos.java            # Request & response records
├── model/
│   ├── Todo.java                # Todo JPA entity (linked to User)
│   └── User.java                # User JPA entity
├── repository/
│   ├── TodoRepository.java
│   └── UserRepository.java
├── security/
│   ├── JwtAuthFilter.java       # Extracts & validates Bearer tokens
│   ├── JwtService.java          # Generates & parses JWTs
│   └── SecurityConfig.java      # Stateless security filter chain
└── Application.java
```

---

## Environment Variables
The application loads environment variables at **runtime** (never baked into the `.jar`).

* **Locally:** Loaded automatically from a `.env` file in the project root via `spring.config.import=optional:file:.env[.properties]`.
* **Production (alwaysdata):** Loaded directly from the server's **Environment** settings.

Create a `.env` file in the project root (and ensure `.env` is listed in `.gitignore`):

```env
DB_HOST=localhost
DB_PORT=3306
DB_NAME=todo_local
DB_USER=root
DB_PASSWORD=your_local_password
JWT_SECRET=your_256_bit_secret_key_at_least_32_chars_long
```

Generate a secure `JWT_SECRET` using Python:

```bash
python -c "import secrets; print(secrets.token_urlsafe(32))"
```

---

## Running Locally
1. Ensure MariaDB/MySQL is running locally and the database exists.
2. Start the application:
   ```bash
   ./mvnw spring-boot:run
   ```
3. The API will be available at `http://localhost:8080`.

---

## Building for Production
Package the application into an executable `.jar` (skipping tests if no local test DB is active):

```bash
./mvnw clean package -DskipTests
```

The output file will be generated at `target/todo-0.0.1-SNAPSHOT.jar` (rename to `app.jar` when uploading).

---

## Deploying on alwaysdata (256 MB RAM Plan)
1. Upload `app.jar` to `/home/<user>/app/app.jar`.
2. In **Web > Sites**, create/edit a **User program** site with:
   * **Working directory:** `/home/<user>/app`
   * **Command:**
     ```bash
     java25 -Xms64m -Xmx112m -XX:MaxMetaspaceSize=96m -Xss256k -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -jar app.jar --server.port=$PORT --server.address=::
     ```
   * **Environment:** Add `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, and `JWT_SECRET`.

---

## API Endpoints

### Authentication (Public)
| **Method** | **Endpoint** | **Body** | **Description** |
|---|---|---|---|
| `POST` | `/api/auth/register` | `{"email": "...", "password": "..."}` | Registers a new user & returns a JWT |
| `POST` | `/api/auth/login` | `{"email": "...", "password": "..."}` | Authenticates user & returns a JWT |

### Todos (Requires `Authorization: Bearer <token>`)
| **Method** | **Endpoint** | **Body** | **Description** |
|---|---|---|---|
| `GET` | `/api/todos` | — | Get all todos for the logged-in user |
| `GET` | `/api/todos/{id}` | — | Get a specific todo owned by the user |
| `POST` | `/api/todos` | `{"title": "...", "completed": false}` | Create a new todo |
| `PUT` | `/api/todos/{id}` | `{"title": "...", "completed": true}` | Update an existing todo |
| `DELETE` | `/api/todos/{id}` | — | Delete a todo |

---

## Testing with IntelliJ HTTP Client (`requests.http`)
```http
@host = http://localhost:8080

### Register
POST {{host}}/api/auth/register
Content-Type: application/json

{
  "email": "alex@example.com",
  "password": "password123"
}

### Login (auto-saves token)
POST {{host}}/api/auth/login
Content-Type: application/json

{
  "email": "alex@example.com",
  "password": "password123"
}

> {% client.global.set("auth_token", response.body.token); %}

### Create Todo
POST {{host}}/api/todos
Authorization: Bearer {{auth_token}}
Content-Type: application/json

{
  "title": "Deploy Todo App",
  "completed": false
}

### Get All My Todos
GET {{host}}/api/todos
Authorization: Bearer {{auth_token}}
```
