Feature: Tasks API

  Scenario: client makes call to GET /tasks
    When the client calls GET Tasks
    Then the api returns with status code 200

  Scenario: list is empty when no task exists
    When the client calls GET Tasks
    Then the api returns with status code 200
    And the response contains 0 tasks

  Scenario: list returns every stored task
    Given a task exists with id 1 and title "First"
    And a task exists with id 2 and title "Second"
    When the client calls GET Tasks
    Then the api returns with status code 200
    And the response contains 2 tasks

  Scenario: get an existing task by id
    Given a task exists with id 5 and title "Existing"
    When the client calls GET Task with id 5
    Then the api returns with status code 200
    And the response task has id 5

  Scenario: get an unknown task by id
    When the client calls GET Task with id 999
    Then the api returns with status code 404

  Scenario: create a task with a client-supplied id
    When the client creates a task with id 42 and title "Supplied id"
    Then the api returns with status code 200
    And the response task has id 42

  Scenario: create a task without an id gets the next id
    Given a task exists with id 7 and title "Highest"
    When the client creates a task titled "No id" without an id
    Then the api returns with status code 200
    And the response task has id 8

  Scenario: create a task with a completion date in ISO-8601 UTC
    When the client creates a task with id 11 titled "Done" completed at "2026-12-16T18:54:02Z"
    Then the api returns with status code 200
    And the response task has completionDate "2026-12-16T18:54:02Z"
    When the client calls GET Task with id 11
    Then the api returns with status code 200
    And the response task has completionDate "2026-12-16T18:54:02Z"

  Scenario: create a task without a completion date
    When the client creates a task titled "Open" without an id
    Then the api returns with status code 200
    And the response task has no completionDate

  Scenario: delete an existing task
    Given a task exists with id 3 and title "To delete"
    When the client deletes the task with id 3
    Then the api returns with status code 204
    When the client calls GET Task with id 3
    Then the api returns with status code 404

  Scenario: delete an unknown task
    When the client deletes the task with id 999
    Then the api returns with status code 204
