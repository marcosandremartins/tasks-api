# Design

## Context

The app is a small layered Spring service: `TaskController` -> `TaskService` -> `TaskRepository` (JPA, H2 in memory), with constructor injection throughout. See proposal.md for motivation.

Findings from spikes in temporary copies (repository untouched):
- JDK 25 needs a newer Lombok (compile error `TypeTag :: UNKNOWN` with 1.18.34) and a Spring version whose ASM reads Java 25 class files. Boot 3.3.5 fails on both.
- Boot 4.2.0 + Cucumber 8.1.0 + REST Assured 7.0.0 compiles and starts the app on JDK 25.
- Boot 4.2.0 manages Lombok 1.18.48, AssertJ 3.27.7, `maven-compiler-plugin` 3.16.0 and `maven-enforcer-plugin` 3.6.3. It does **not** manage REST Assured, springdoc or Cucumber.
- The existing test fails on `main` with `Connection refused`. After the upgrade the engine still logs the `ConnectException` but Maven reports `Tests run: 0` and `BUILD SUCCESS`, so the pass/fail signal cannot be trusted yet.

## Goals / Non-Goals

**Goals:**
- Build and run on Java 25 / Spring Boot 4.2.0 with the smallest possible `pom.xml`, relying on Boot dependency management wherever it applies.
- A test suite whose result is trustworthy, so the upgrade is verified.
- Keep the existing layering and constructor injection. No new classes are needed for production code.

**Non-Goals:**
- DTOs, `@GeneratedValue`, and PATCH semantics changes (decided out of scope).
- Adding new feature scenarios beyond what is needed to verify the upgrade.

## Decisions

### D1. Spring Boot 4.2.0 as the single platform anchor
Pin only the parent version; let it manage Lombok, AssertJ and the compiler plugin by removing their explicit versions. Alternatives: Boot 3.5.16 (smaller migration, but not "latest stable" as requested).

### D2. Explicit versions only where Boot does not manage them
Keep explicit versions for springdoc (3.3.0) and REST Assured (7.0.0), held as properties like the current `cucumber.version`. Import `io.cucumber:cucumber-bom` 8.1.0 in `dependencyManagement` so the Cucumber artifacts need no version tags. Alternative: keep per-dependency versions (rejected: repeats the drift problem).

### D3. Toolchain enforcement via `maven-enforcer-plugin`
Add the plugin (version managed by Boot) with `requireJavaVersion [25,)` and `requireMavenVersion [3.9,)`. Keep `<java.version>25</java.version>`; the parent maps it to the compiler `release`, so the compiler plugin's `<source>`/`<target>` are removed. The Lombok `annotationProcessorPaths` entry stays (since JDK 23 javac does not run processors found only on the classpath), now without a version because Boot manages it.

### D4. Make the integration test self-contained
`TasksApiIntegrationTests` switches to `@SpringBootTest(webEnvironment = RANDOM_PORT)`. The `@Before` hook sets `RestAssured.baseURI`/`port`/`basePath` from the injected local server port, replacing `service.url=http://localhost:8080/api`. The test `service.url` property is removed. Check the Boot 4 location of `@LocalServerPort` and of the web test support (Boot 4 modularized test support; if `spring-boot-starter-test` does not provide it, add the matching Boot 4 test starter). The class remains the single Cucumber Spring context configuration (SRP: it only configures context and RestAssured; steps stay in `TasksSteps`).

### D5. Verify that failures fail the build
After D4, confirm that `mvn test` counts the scenario (not `Tests run: 0`) and that a deliberately broken assertion produces BUILD FAILURE. Finding during apply: with the Boot-managed surefire (3.6.1) the standalone Cucumber engine runs the scenarios but surefire reports `Tests run: 0` (3.5.4 to 3.6.1 behave the same; only 3.2.5 counted them). Configuration alone did not help, so a JUnit Platform `@Suite` class (`CucumberSuiteTests`, plus `junit-platform-suite` managed by Boot) owns Cucumber discovery and surefire counts it as a test. `cucumber.features` is removed from `junit-platform.properties` so the engine no longer runs a second, uncounted time. The temporary broken assertion is reverted before finishing. Alternative: trust the fixed test without proof (rejected by the user).

### D6. `Task.completionDate` becomes `Instant`
Replace `java.util.Date` with `java.time.Instant` and remove `@DateTimeFormat` (it never affected JSON bodies). Jackson 3 writes `Instant` as ISO-8601 natively, and Hibernate 7 maps it to a timestamp. Alternatives: `LocalDateTime` (zone-ambiguous), `OffsetDateTime` (heavier mapping). This is the only intentional API change (**BREAKING** for clients that read epoch milliseconds).

### D7. Small, behavior-preserving cleanups
- `TaskService.deleteTaskById`: `repository.deleteById(id)` (Spring Data's delete by id is a no-op for a missing id, so the 204 contract is unchanged).
- Rename `_taskService`/`_taskRepository` to `taskService`/`taskRepository` and use plain `this.x = x`.
- Remove the redundant `@Repository` (Spring Data repositories are detected without it).
- Remove `spring.jpa.database-platform` (Hibernate detects H2).
- Remove the unused JUnit 4 `cucumber-junit` dependency (the JUnit Platform engine is used).
- Boot 4 leftovers found in review: use `spring-boot-starter-webmvc` (`spring-boot-starter-web` is deprecated), and add `spring-boot-h2console` so `spring.h2.console.enabled=true` keeps serving `/h2-console` (the console moved to its own module in Boot 4). The REST Assured `json-path` test dependency is declared as its relocated name `json-path-gpath`. The Cucumber suite selects the `features` package with `@SelectPackages`.
- Makefile: add `test` to `.PHONY`. `.gitignore`: remove duplicate entries (`bin/`, `build/`, `*.bak`). README: Java 25.
`findMaxId()` and the `MAX(id)+1` logic stay because client-supplied ids remain supported.

## Risks / Trade-offs

- [Boot 4 / Spring 7 / Jackson 3 / Hibernate 7 migration surprises] -> The app is tiny (1 entity, 1 controller, 1 service); the spike started cleanly; the verified test covers startup and `GET /tasks`. Review the Boot 4 migration guide for removed properties during apply.
- [Only one scenario protects the upgrade] -> Add scenarios only if needed to cover the `completionDate` format change; keep scope small.
- [REST Assured 7 / Cucumber 8 are new majors] -> Spike-verified together; fall back to REST Assured 6.3.0 or Cucumber 7.34.9 if a real incompatibility appears, and record it.
- [Springdoc 3.x with Boot 4 not exercised by tests] -> Smoke check that `/v3/api-docs` responds during verification.
- [Developers on JDK 21 now fail fast] -> Intended; enforcer message and README state the requirement.
- [Java 25 warnings from Lombok (`sun.misc.Unsafe`) and Mockito self-attach] -> Informational only; not addressed here.
