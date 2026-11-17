package com.taskmanager.v0.service;

import com.taskmanager.v0.model.Task;
import com.taskmanager.v0.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;

    public  TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task createTask(Task task) {

        return taskRepository.saveTask(task);
    }

    public List<Task> getAllTasks() {

        return taskRepository.findAll();
    }

    public Task getTaskById(Long id) {

        return taskRepository.findById(id);
    }

    public List<Task> getTasksByUserId(Long id) {

        return taskRepository.findTasksByUserId(id);
    }

    public Task updateTask(Long id, Task updatedBody) {
        Task currentTask = taskRepository.findById(id);

        if (currentTask == null) return null;

        currentTask.setTitle(updatedBody.getTitle());
        currentTask.setDescription(updatedBody.getDescription());
        currentTask.setCompleted(updatedBody.isCompleted());

        return taskRepository.saveTask(currentTask);
    }

    public boolean deleteTask(Long id) {

        return taskRepository.deleteById(id) == 1;
    }

    public List<Task> getByCompleted(Boolean completed) {

        return taskRepository.findByCompleted(completed);
    }
}
