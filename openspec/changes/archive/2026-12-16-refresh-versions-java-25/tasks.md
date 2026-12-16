# Tasks

## 1. Platform and dependency upgrade (pom.xml)

- [x] 1.1 Set `java.version` to 25 and the Spring Boot parent to 4.2.0; verify `mvn -q compile` succeeds on JDK 25
- [x] 1.2 Remove the Lombok, AssertJ and compiler-plugin version pins (and the compiler `<source>`/`<target>`), keeping the Lombok `annotationProcessorPaths` entry; verify `mvn help:effective-pom` shows the Boot-managed versions (Lombok 1.18.48, AssertJ 3.27.7, compiler plugin 3.16.0)
- [x] 1.3 Bump springdoc to 3.3.0 and REST Assured to 7.0.0 as properties; import `cucumber-bom` 8.1.0 and drop per-artifact Cucumber versions; verify `mvn dependency:tree` resolves with no version errors
- [x] 1.4 Remove the unused `cucumber-junit` dependency; verify the build still resolves and the Cucumber engine still discovers the feature
- [x] 1.5 Add `maven-enforcer-plugin` requiring Java [25,) and Maven [3.9,); verify `mvn validate` passes on JDK 25 and fails with the enforcer message when run with JDK 21 (`JAVA_HOME` pointed at the installed JDK 21)

## 2. Trustworthy integration test

- [x] 2.1 Switch `TasksApiIntegrationTests` to `webEnvironment = RANDOM_PORT` and configure RestAssured base URI, port and base path from the local server port (check the Boot 4 package of `@LocalServerPort` and add the matching Boot 4 test starter only if `spring-boot-starter-test` lacks it); verify the `GET /tasks` scenario passes with nothing listening on 8080
- [x] 2.2 Remove the obsolete `service.url` property from `src/test/resources/application.properties`; verify `mvn test` still passes
- [x] 2.3 Verify surefire counts the scenario (report shows at least one executed test, not `Tests run: 0`); if not, fix the surefire/junit-platform configuration
- [x] 2.4 Temporarily break the scenario assertion (for example expect status 500) and verify `mvn test` ends with BUILD FAILURE and a non-zero exit code; revert the change and verify the build is green again
- [x] 2.5 Add a scenario that POSTs a task with `completionDate` `2026-12-16T18:54:02Z` and verify the response returns the same ISO-8601 value (this scenario must pass after group 3 and fail with the old `Date` type)

## 3. Code changes

- [x] 3.1 Change `Task.completionDate` to `java.time.Instant` and remove `@DateTimeFormat`; verify the scenario from 2.5 passes and the H2 schema stores a timestamp
- [x] 3.2 Rename `_taskService` and `_taskRepository` to `taskService` and `taskRepository` with plain `this.x = x` assignments; verify the project compiles and tests pass
- [x] 3.3 Replace the find-then-delete in `TaskService.deleteTaskById` with `deleteById`; add a scenario for `DELETE` of an existing and of an unknown id (both return 204) and verify it passes
- [x] 3.4 Remove the redundant `@Repository` from `TaskRepository` and `spring.jpa.database-platform` from `application.properties`; verify the application starts and `mvn test` passes
- [x] 3.5 Keep `findMaxId()` and client-supplied id behavior; add scenarios for POST with an explicit id and POST without one, and verify they pass

## 4. Housekeeping, docs and final verification

- [x] 4.1 Add `test` to the Makefile `.PHONY` line; verify `make test` runs the suite
- [x] 4.2 Remove duplicate entries in `.gitignore`; verify `git status` still ignores `target/` and IDE folders
- [x] 4.3 Update README prerequisite to Adoptium Java 25 and mention Maven 3.9+; verify the link and text read correctly
- [x] 4.4 Run `mvn clean verify` on JDK 25 and verify BUILD SUCCESS with the scenarios counted; start the app with `make run` and verify `GET /api/tasks` returns 200 and `/v3/api-docs` responds
- [x] 4.5 Run `mvn versions:display-dependency-updates` and `display-plugin-updates` and verify no project-controlled dependency has a newer stable version (Boot-managed transitive entries that are intentionally held back by Boot are acceptable)

## Workflow follow-up

- Review the change, then archive it after review requirements are satisfied.
