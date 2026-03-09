# JSON Dataset Engine
A production-quality Spring Boot 3.2 REST API that allows inserting JSON records into named datasets and querying them with dynamic group-by and sort-by operations backed by PostgreSQL JSONB.
All JSON payloads are stored as PostgreSQL JSONB, enabling efficient storage and potential future indexing directly in the database.

---

## Setup Instructions

### Prerequisites

- Java 17+
- Maven 3.8+
- PostgreSQL 13+ or Any Online PostgreSQL Database URI

### 1. Clone Repository 

```bash
git clone https://github.com/mrDeepakk/json-dataset.git
cd json-dataset
```

### 2. Configure `application.properties`

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://aws-1-ap-southeast-1.pooler.supabase.com:5432/postgres?sslmode=require
spring.datasource.username=postgres.username
spring.datasource.password=YOUR_PASSWORD
```

### 3. Build & Run

```bash
# Build
.\mvnw clean package -DskipTests

# Run
.\mvnw spring-boot:run
```

The application starts on **http://localhost:8080**

### 4. Swagger UI

Open: **http://localhost:8080/swagger-ui/index.html**
