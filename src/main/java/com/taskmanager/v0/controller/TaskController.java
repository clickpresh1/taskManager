package com.taskmanager.v0.controller;

import com.taskmanager.v0.model.Task;
import com.taskmanager.v0.repository.TaskRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    public final TaskRepository taskRepository;

    public TaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @PostMapping
    public Task createTask(@RequestBody Task task) {

        return taskRepository.saveTask(task);
    }


    @GetMapping("/{id}")
    public Task getTaskById(@PathVariable Long id) {
        Task task = taskRepository.findById(id);

        if (task == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Task with ID " + id + " not found");
        }

        return task;
    }

    @GetMapping
    public List<Task> getAllTasks(@RequestParam(required = false) Boolean completed) {
        if (completed == null) return taskRepository.findAll();

        return taskRepository.findByCompleted(completed);
    }

    @PutMapping("/{id}")
    public Task updateTask(@PathVariable Long id, @RequestBody Task updatedTaskBody) {
        Task task = taskRepository.findById(id);

        if (task == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Cannot update. Task with id " + id + " not found"
            );
        }

        task.setTitle(updatedTaskBody.getTitle());
        task.setDescription(updatedTaskBody.getDescription());
        task.setCompleted(updatedTaskBody.isCompleted());

        taskRepository.saveTask(task);

        return task;
    }

    @DeleteMapping("/{id}")
    public void deleteTaskById(@PathVariable Long id) {
        if (taskRepository.findById(id) == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Task with id: " + id + " not found"
            );
        }

        taskRepository.deleteById(id);
    }

}
