# URL Shortener Service

A simple URL shortener service built with Spring Boot, supporting Base62 encoding/decoding and random short code generation. Includes Swagger/OpenAPI documentation and comprehensive unit tests.

## Features
- Shorten long URLs to short codes using Base62 encoding or random keys
- Retrieve original URLs from short codes
- RESTful API endpoints
- Swagger UI for API documentation
- JPA/Hibernate for persistence
- Unit tests for service and utility classes

## Requirements
- Java 21 or 25 (see `build.gradle` for toolchain)
- Gradle 8.x
- (Optional) Docker for database

## Getting Started

### 1. Clone the Repository
```bash
git clone <your-repo-url>
cd urlshortner
```

### 2. Configure Java Version
Ensure your JAVA_HOME is set to Java 21 or 25. Example for Java 21:
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

### 3. Build the Project
```bash
./gradlew build
```

### 4. Run the Application
```bash
./gradlew bootRun
```

The service will start on the default port (see `src/main/resources/application.properties`).

### 5. Access Swagger UI
Open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) or `/swagger-ui/index.html` for interactive API docs.

## API Endpoints
- `POST /shorten` - Shorten a long URL
- `GET /{shortCode}` - Redirect to the original URL
- `GET /v3/api-docs` - OpenAPI spec

## Testing
Run all tests:
```bash
./gradlew test
```

## Base62 Utility
- Custom Base62 encoder/decoder in `com.url.api.util.Base62`
- Unit tests in `src/test/java/com/url/api/util/Base62Test.java`
- Handles zero, positive numbers, random values, and invalid input

## Troubleshooting
- **Port in use**: Change the port in `application.properties` or free the port.
- **Java version errors**: Ensure JAVA_HOME matches the required version.
- **Swagger 500 errors**: Check for missing dependencies or misconfiguration.
- **Lombok issues**: Ensure Lombok version is compatible with your Java version.

## Dependencies
- Spring Boot
- Spring Data JPA
- H2/PostgreSQL/MySQL (configurable)
- io.seruco.encoding:base62 (optional, for external Base62)
- JUnit 5, Mockito

## License
MIT

---

**Author:** Khasim

