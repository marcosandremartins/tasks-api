package com.training.tasks.api.steps;

import com.training.tasks.api.repository.TaskRepository;
import io.cucumber.java.Before;

public class TaskDataHooks {

    private final TaskRepository taskRepository;

    public TaskDataHooks(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Before
    public void cleanTasks() {
        taskRepository.deleteAll();
    }
}
