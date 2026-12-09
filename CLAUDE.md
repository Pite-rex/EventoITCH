# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

### Building and Running
* **Build:** `./mvnw clean package`
* **Run:** `./mvnw spring-boot:run`

### Testing
* **Run all tests:** `./mvnw test`
* **Run a single test class:** `./mvnw test -Dtest=ClassName`

## Architecture and Structure

This project is a Spring Boot application following a standard layered architecture:

* **`reyes.itch.controller`**: Handles HTTP requests, manages UI model population, and directs to Thymeleaf views.
* **`reyes.itch.service`**: Contains the business logic. Controllers interact with these services for data manipulation.
* **`reyes.itch.repository`**: Interfaces extending `JpaRepository` for data access via Spring Data JPA.
* **`reyes.itch.model`**: JPA Entities mapping to the database schema.
* **`reyes.itch.security`**: Security configuration (`SeguridadConfig`) and custom logic for module-based access control (`AccesoPorModulo`).
* **`src/main/resources/templates`**: Thymeleaf HTML templates.
* **`src/main/resources/static`**: Static assets (CSS, JS, images, libraries).

### Key Security Notes
Access control is centrally managed in `SeguridadConfig.java` and further refined by `AccesoPorModulo.java`. When adding new routes or modifying existing ones, ensure the corresponding role requirements are updated in both files.

### Configuration
* **Database:** Configured in `src/main/resources/application.properties`. It targets a MySQL database named `tspproyecto`.
* **File paths:** Image and constancia upload paths are defined in `application.properties` (e.g., `app.ruta.imagenes`).
