# build-toolchain Specification

## Purpose

Defines the toolchain the project must build with and the guarantee that its automated tests are a trustworthy gate, so that platform upgrades can be verified instead of silently passing.

## Requirements

### Requirement: Required Java and Maven versions
The build SHALL require Java 25 or later and Maven 3.9 or later, and SHALL fail with a clear message when either requirement is not met.

#### Scenario: Supported toolchain
- **WHEN** a developer runs `mvn test` with JDK 25 and Maven 3.9 or later
- **THEN** the build passes the toolchain check and continues

#### Scenario: Older JDK
- **WHEN** a developer runs `mvn test` with JDK 21
- **THEN** the build fails before compiling and reports that Java 25 or later is required

### Requirement: Self-contained integration test
The integration test suite SHALL start the application on a random free port and call it there, without depending on a server that is already running.

#### Scenario: Run tests with nothing listening on port 8080
- **WHEN** a developer runs `mvn test` and nothing is listening on port 8080
- **THEN** the `GET /api/tasks` scenario runs against the application started by the test and passes with status 200

### Requirement: Failing scenarios fail the build
The build SHALL count every Cucumber scenario as an executed test and SHALL fail when any scenario fails or errors.

#### Scenario: Scenarios are counted
- **WHEN** a developer runs `mvn test`
- **THEN** the test report shows at least one executed scenario instead of zero tests

#### Scenario: A scenario fails
- **WHEN** a scenario assertion is made to fail
- **THEN** `mvn test` ends with BUILD FAILURE and a non-zero exit code
