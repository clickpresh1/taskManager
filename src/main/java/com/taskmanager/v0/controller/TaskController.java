package com.taskmanager.v0.controller;

import com.taskmanager.v0.model.Task;
import com.taskmanager.v0.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public Task createTask(@RequestBody Task task) {

        return  taskService.createTask(task);
    }

    @GetMapping("/{id}")
    public  Task getTaskById(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);

        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task with ID " + id + " not found");
        }

        return task;
    }

    @GetMapping
    public List<Task> getAllTasks(@RequestParam(required = false) Boolean completed) {
        if (completed == null) return taskService.getAllTasks();

        return taskService.getByCompleted(completed);
    }

    @PutMapping("/{id}")
    public Task updateTask(@PathVariable Long id, @RequestBody Task updatedBody) {
        Task currentTask = taskService.updateTask(id, updatedBody);

        if (currentTask == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot update. Task with id " + id + " not found");
        }

        return currentTask;
    }

    @DeleteMapping("/{id}")
    public void deleteTaskById(@PathVariable Long id) {
        boolean deleted = taskService.deleteTask(id);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task with id: " + id + " not found");
        }
    }
}