#  Recipes API

A Spring Boot-based **Recipes Management Backend** that fetches recipe data from a 3rd-party API (`https://dummyjson.com/recipes`), stores it in an in-memory H2 database, and exposes RESTful APIs for clients to search and fetch recipes efficiently.

---

##  Features

- **Modular 3-Layer Architecture** — Controller → Service → Repository  
- **External API Integration** — Loads recipes from `https://dummyjson.com/recipes`  
- **Optimized and Resilient** — Handles network errors gracefully and avoids redundant API calls  
- **Clean Code Practices** — Logging, Exception handling, Config externalization  
- **RESTful Endpoints** — For fetching and searching recipes  
- **Swagger/OpenAPI Documentation** — Available at `/swagger-ui/index.html`  
- **In-memory H2 Database** — Lightweight, auto-configured storage for recipes  
- **Test Coverage with JaCoCo** — Integrated code coverage reports  

---

## Project Structure

com.recipes.recipes_api
│
├── controller # REST Controllers (API layer)
├── service # Business logic
├── repository # JPA Repositories (DB layer)
├── model # Entity classes
├── exception # Custom exceptions + Global handler
└── config # Configuration beans (Swagger, etc.)


---

## ⚙️ Tech Stack

| Layer | Technology |
|-------|-------------|
| **Backend Framework** | Spring Boot 3.x |
| **Language** | Java 17 |
| **Build Tool** | Maven |
| **Database** | H2 (in-memory) |
| **API Documentation** | Swagger / Springdoc OpenAPI |
| **Testing** | JUnit 5, Mockito |
| **Coverage Tool** | JaCoCo |

---

## 🧩 Environment Configuration

All configurable parameters are externalized via `application.properties`.

```properties
server.port=8080
spring.datasource.url=jdbc:h2:mem:recipesdb
recipes.api.url=https://dummyjson.com/recipes

---

## 🧠 REST API Endpoints

| Method | Endpoint | Description |
|---------|-----------|-------------|
| **POST** | `/api/recipes/load` | Loads recipes from external API into in-memory DB |
| **GET** | `/api/recipes/{id}` | Fetches recipe details by ID |
| **GET** | `/api/recipes/search?query=term` | Searches recipes by name or cuisine |

---

## 📘 API Documentation

Swagger UI is available once the app is running:

👉 **URL:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

---

## 🧪 Running Tests & Generating Coverage

Run all tests:
```bash
mvn clean test
