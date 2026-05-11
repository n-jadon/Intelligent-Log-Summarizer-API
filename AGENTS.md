# AGENTS.md - Intelligent Log Summarizer API

## Tech Stack
- **Java 17** (configured in `pom.xml` properties)
- **Spring Boot 4.x** (parent version 4.0.6 in `pom.xml`)
- **Maven** (with wrapper scripts `mvnw`/`mvnw.cmd`)
- **Lombok** (annotation processor configured in `pom.xml` for compile/test phases)

## Architecture
- Standard Spring Boot MVC application structure
- Main package: `com.nj.ilsa`
- Application class: `IntelligentLogSummarizerApiApplication.java`
- Configuration: `application.yaml` (currently minimal, app name only)
- REST API focused (spring-boot-starter-webmvc dependency)

## Coding Conventions
- Prefer **constructor injection** over field injection for Spring beans
- Use Lombok annotations for boilerplate code (getters, setters, constructors)
- Package structure follows standard Maven layout: `src/main/java`, `src/test/java`

## Build & Run
- Build: `./mvnw clean compile` (or `mvnw.cmd` on Windows)
- Run: `./mvnw spring-boot:run`
- Test: `./mvnw test`
- Dev mode: Spring Boot DevTools enabled for hot reload

## Dependencies
- Core: `spring-boot-starter-webmvc` for web endpoints
- Dev: `spring-boot-devtools` (runtime, optional)
- Test: `spring-boot-starter-webmvc-test` for integration tests

## Key Files
- `pom.xml`: Maven config with Spring Boot parent, Java 17, Lombok setup
- `src/main/resources/application.yaml`: App configuration
- `src/main/java/com/nj/ilsa/IntelligentLogSummarizerApiApplication.java`: Main Spring Boot class
- `src/test/java/com/nj/ilsa/IntelligentLogSummarizerApiApplicationTests.java`: Basic context load test

## Future Patterns
- Expect REST controllers in `com.nj.ilsa.controller` package
- Services in `com.nj.ilsa.service` for log summarization logic
- Models/DTOs in `com.nj.ilsa.model` or `com.nj.ilsa.dto`
- Constructor injection for all @Autowired dependencies</content>
<parameter name="filePath">C:\Users\nitin\IdeaProjects\Intelligent Log Summarizer API\AGENTS.md
