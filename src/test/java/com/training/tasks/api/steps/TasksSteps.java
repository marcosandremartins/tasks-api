package com.training.tasks.api.steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.assertj.core.api.Assertions.assertThat;

public class TasksSteps {

    private static final String TASKS_PATH = "/tasks";
    private static final String TASK_PATH = "/tasks/{id}";

    private Response response;

    @Given("a task exists with id {long} and title {string}")
    public void a_task_exists_with_id_and_title(long id, String title) {
        postTask(taskBody(id, title, null));
        assertThat(response.getStatusCode()).isEqualTo(200);
    }

    @When("the client calls GET Tasks")
    public void the_client_calls_GET_Tasks() {
        response = when().get(TASKS_PATH);
    }

    @When("the client calls GET Task with id {long}")
    public void the_client_calls_GET_Task_with_id(long id) {
        response = when().get(TASK_PATH, id);
    }

    @When("the client creates a task with id {long} and title {string}")
    public void the_client_creates_a_task_with_id_and_title(long id, String title) {
        postTask(taskBody(id, title, null));
    }

    @When("the client creates a task titled {string} without an id")
    public void the_client_creates_a_task_without_an_id(String title) {
        postTask(taskBody(null, title, null));
    }

    @When("the client creates a task with id {long} titled {string} completed at {string}")
    public void the_client_creates_a_task_completed_at(long id, String title, String completionDate) {
        postTask(taskBody(id, title, completionDate));
    }

    @When("the client deletes the task with id {long}")
    public void the_client_deletes_the_task_with_id(long id) {
        response = when().delete(TASK_PATH, id);
    }

    @Then("the api returns with status code {int}")
    public void the_api_returns_status_code_of(int statusCode) {
        assertThat(response.getStatusCode()).isEqualTo(statusCode);
    }

    @Then("the response contains {int} tasks")
    public void the_response_contains_tasks(int count) {
        assertThat(response.jsonPath().getList("$")).hasSize(count);
    }

    @Then("the response task has id {long}")
    public void the_response_task_has_id(long id) {
        assertThat(response.jsonPath().getLong("id")).isEqualTo(id);
    }

    @Then("the response task has completionDate {string}")
    public void the_response_task_has_completion_date(String completionDate) {
        assertThat(response.jsonPath().getString("completionDate")).isEqualTo(completionDate);
    }

    @Then("the response task has no completionDate")
    public void the_response_task_has_no_completion_date() {
        assertThat(response.jsonPath().getString("completionDate")).isNull();
    }

    private Map<String, Object> taskBody(Long id, String title, String completionDate) {
        Map<String, Object> body = new LinkedHashMap<>();
        if (id != null) {
            body.put("id", id);
        }
        body.put("title", title);
        if (completionDate != null) {
            body.put("completionDate", completionDate);
        }
        return body;
    }

    private void postTask(Map<String, Object> body) {
        response = given().contentType(ContentType.JSON).body(body).when().post(TASKS_PATH);
    }
}
