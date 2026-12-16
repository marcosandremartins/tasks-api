# Proposal

## Why

The project builds on Java 21 and Spring Boot 3.3.5, with several dependency versions pinned by hand. The goal is to move to Java 25 and to the latest stable version of every dependency. Java 25 cannot be adopted on its own: Lombok 1.18.34 does not compile on JDK 25, and Spring Boot 3.3.5 cannot read Java 25 class files, so the test application context fails to load. The upgrade therefore has to include Spring Boot (now 4.2.0) and the libraries that depend on it.

The only automated test is already broken on `main`. It calls `http://localhost:8080/api` while `@SpringBootTest` uses a mock web environment, so nothing listens. Maven still reports `Tests run: 0` and `BUILD SUCCESS`. The upgrade cannot be verified until the test works and a failing scenario fails the build.

## What Changes

- Raise the Java baseline from 21 to 25 and enforce it (Java >= 25, Maven >= 3.9) with `maven-enforcer-plugin`.
- Upgrade the Spring Boot parent from 3.3.5 to 4.2.0.
- Upgrade explicitly versioned dependencies to their latest stable version: springdoc-openapi 2.3.0 -> 3.3.0, Cucumber 7.20.1 -> 8.1.0 (managed through `cucumber-bom`), REST Assured 5.5.0 -> 7.0.0.
- Remove version pins that Spring Boot 4.2.0 already manages: Lombok, AssertJ, and `maven-compiler-plugin` (including its `<source>`/`<target>`).
- Fix the integration test: use a random server port and point REST Assured at it instead of the fixed `localhost:8080` URL.
- Verify that a failing Cucumber scenario fails the Maven build, and adjust the test configuration if it does not.
- Change `Task.completionDate` from `java.util.Date` to `java.time.Instant` and drop `@DateTimeFormat`. **BREAKING**: the JSON value changes from epoch milliseconds to an ISO-8601 UTC string (for example `2026-12-16T18:54:02Z`).
- Clean up code and configuration made redundant by the upgrade:
  - Remove the unused `cucumber-junit` (JUnit 4) dependency.
  - Remove `spring.jpa.database-platform=org.hibernate.dialect.H2Dialect`.
  - Remove the redundant `@Repository` annotation on `TaskRepository`.
  - Use `deleteById` in `TaskService.deleteTaskById`.
  - Rename the `_`-prefixed fields in `TaskService` and `TaskController`.
  - Add `test` to the Makefile `.PHONY` line.
  - Remove the duplicate entries in `.gitignore`.
- Update the README prerequisite from Java 21 to Java 25.

Explicitly out of scope (decided during exploration): request/response DTOs, `@GeneratedValue` for ids (client-supplied ids stay supported and `findMaxId()` stays), and the PATCH behavior that resets `completed` when it is omitted.

## Capabilities

### New Capabilities
- `task-api`: Observable behavior of the `/api/tasks` REST resource that this change touches: listing tasks, client-supplied ids, and the ISO-8601 UTC format of `completionDate`.
- `build-toolchain`: Build and test guarantees: required Java and Maven versions, and a test suite whose failing scenarios fail the build.

### Modified Capabilities
<!-- None. The project has no existing specs under openspec/specs/. -->

## Impact

- **Code**: `Task` (field type and annotation), `TaskService`, `TaskController`, `TaskRepository`, `TasksApiIntegrationTests`, `TasksSteps`.
- **Build**: `pom.xml` (parent, properties, dependencies, enforcer and compiler plugin configuration), `Makefile`, `.gitignore`, `src/main/resources/application.properties`, `src/test/resources/junit-platform.properties`.
- **Docs**: `README.md`.
- **API**: `completionDate` JSON format changes for consumers (breaking). Other endpoints and payloads are unchanged.
- **Dependencies**: major upgrades (Spring Boot 3 -> 4, Spring Framework 6 -> 7, Hibernate 6 -> 7, Jackson 2 -> 3, springdoc 2 -> 3, Cucumber 7 -> 8, REST Assured 5 -> 7).
- **Developers and CI**: JDK 25 and Maven 3.9 or later are required to build.
