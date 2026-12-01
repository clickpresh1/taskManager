package com.taskmanager.v0.controller;

import com.taskmanager.v0.dto.UserResponse;
import com.taskmanager.v0.model.Task;
import com.taskmanager.v0.service.TaskService;
import com.taskmanager.v0.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;
    private final UserService userService;

    public TaskController(TaskService taskService, UserService userService) {
        this.taskService = taskService;
        this.userService = userService;
    }

    private Long getCurrentUserId(Principal principal) {
        UserResponse user = userService.getUserByUsername(principal.getName());

        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found");

        return user.getId();
    }

    private void resolveAssignee(Task task) {
        String theAssignedUsername = task.getAssignedUsername();

        if ((theAssignedUsername != null) && (!theAssignedUsername.isBlank())) {
            UserResponse assignee = userService.getUserByUsername(theAssignedUsername);

            if (assignee == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Assignee with username '" + theAssignedUsername + "' not found");
            }

            task.setAssignedTo(assignee.getId());
        }
    }

    @PostMapping
    public Task createTask(@Valid @RequestBody Task task, Principal principal) {
        task.setUserId(getCurrentUserId(principal));

        resolveAssignee(task);

        return  taskService.createTask(task);
    }

    @GetMapping("/{id}")
    public  Task getTaskById(@PathVariable Long id, Principal principal) {
        Task task = taskService.getTaskById(id);

        if (task == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task with ID " + id + " not found");
        }

        Long currentUserId = getCurrentUserId(principal);
        boolean isAdmin = "admin".equals(principal.getName());
        boolean isCreator = currentUserId.equals(task.getUserId());
        boolean isAssignee = currentUserId.equals(task.getAssignedTo());

        if ((!isAdmin) && (!isCreator) && (!isAssignee)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied!");
        }

        return task;
    }

    @GetMapping
    public List<Task> getMyTasks(@RequestParam(required = false) Boolean completed, Principal principal) {
        Long userId = getCurrentUserId(principal);

        List<Task>myTasks = "admin".equals(principal.getName()) ? taskService.getAllTasks() : taskService.getTasksByUserId(userId);

        if (completed != null) {
            return myTasks.stream()
                    .filter(task -> completed.equals(task.isCompleted()))
                    .toList();
        }

        return myTasks;
    }

//    @GetMapping
//    public List<Task> getAllTasks(@RequestParam(required = false) Boolean completed) {
//        if (completed == null) return taskService.getAllTasks();
//
//        return taskService.getByCompleted(completed);
//    }

    @PutMapping("/{id}")
    public Task updateTask(@PathVariable Long id, @Valid @RequestBody Task updatedBody, Principal principal) {
        Task currentTask = taskService.getTaskById(id);

        if (currentTask == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cannot update. Task with id " + id + " not found");
        }

        Long currentUserId = getCurrentUserId(principal);
        boolean isAdmin = "admin".equals(principal.getName());
        boolean isCreator = currentUserId.equals(currentTask.getUserId());
        boolean isAssignee = currentUserId.equals(currentTask.getAssignedTo());

        if ((!isAdmin) && (!isCreator) && (!isAssignee)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot edit another user's task");
        }

        resolveAssignee(updatedBody);
        updatedBody.setId(id);
        updatedBody.setUserId(currentTask.getUserId());

        return taskService.updateTask(id, updatedBody);
    }

    @DeleteMapping("/{id}")
    public void deleteTaskById(@PathVariable Long id, Principal principal) {
        Task currentTask = taskService.getTaskById(id);

        if (currentTask == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task with id " + id + " not found");
        }

        Long currentUserId = getCurrentUserId(principal);
        boolean isAdmin = "admin".equals(principal.getName());
        boolean isCreator = currentUserId.equals(currentTask.getUserId());

        if ((!isAdmin) && (!isCreator)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot delete this task");
        }

        boolean deleted = taskService.deleteTask(id);

        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Task with id: " + id + " not found");
        }
    }
}