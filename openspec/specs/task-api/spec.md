# task-api Specification

## Purpose

Defines the externally observable behavior of the `/api/tasks` REST resource that clients rely on, so that the platform upgrade can be verified against a stable contract.

## Requirements

### Requirement: List tasks
The system SHALL return all stored tasks as a JSON array from `GET /api/tasks` with status 200.

#### Scenario: List with no tasks
- **WHEN** a client calls `GET /api/tasks` and no task exists
- **THEN** the system responds with status 200 and an empty JSON array

#### Scenario: List with tasks
- **WHEN** a client calls `GET /api/tasks` after two tasks were created
- **THEN** the system responds with status 200 and a JSON array containing both tasks

### Requirement: Retrieve a task by id
The system SHALL return the task with the given id from `GET /api/tasks/{id}`, or status 404 when no such task exists.

#### Scenario: Existing task
- **WHEN** a client calls `GET /api/tasks/{id}` for a stored task
- **THEN** the system responds with status 200 and the task

#### Scenario: Unknown task
- **WHEN** a client calls `GET /api/tasks/{id}` for an id that does not exist
- **THEN** the system responds with status 404

### Requirement: Client-supplied task ids
The system SHALL store a created task under the id supplied by the client, and SHALL assign the next id after the highest existing one when the client supplies none.

#### Scenario: Client supplies an id
- **WHEN** a client calls `POST /api/tasks` with a body that contains `"id": 42`
- **THEN** the system stores the task with id 42 and returns it

#### Scenario: Client omits the id
- **WHEN** a client calls `POST /api/tasks` without an id and the highest existing id is 7
- **THEN** the system stores the task with id 8 and returns it

### Requirement: Completion date in ISO-8601 UTC
The system SHALL read and write the `completionDate` of a task as an ISO-8601 UTC instant string, for example `2026-12-16T18:54:02Z`, and SHALL NOT use epoch milliseconds.

#### Scenario: Create a task with a completion date
- **WHEN** a client calls `POST /api/tasks` with `"completionDate": "2026-12-16T18:54:02Z"`
- **THEN** the system stores the task and the response contains `"completionDate": "2026-12-16T18:54:02Z"`

#### Scenario: Task without a completion date
- **WHEN** a client creates a task without `completionDate`
- **THEN** the system stores the task and returns `completionDate` as null

### Requirement: Delete a task
The system SHALL remove the task with the given id on `DELETE /api/tasks/{id}` and respond with status 204, whether or not the task existed.

#### Scenario: Delete an existing task
- **WHEN** a client calls `DELETE /api/tasks/{id}` for a stored task
- **THEN** the system responds with status 204 and the task is no longer returned by `GET /api/tasks/{id}`

#### Scenario: Delete an unknown task
- **WHEN** a client calls `DELETE /api/tasks/{id}` for an id that does not exist
- **THEN** the system responds with status 204
