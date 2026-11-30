package com.taskmanager.v0.model;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public class Task {
    private Long id, userId, assignedTo;

    @NotBlank(message = "Title is required")
    private String title;

    private String assignedUsername;
    private String description;
    private String priority = "MEDIUM";
    private LocalDate dueDate;
    private boolean completed;

    public Task() {}

    public Task (Long id, Long userId, Long assignedTo, String title, String description, String priority, LocalDate dueDate, boolean completed) {
        this.id = id;
        this.userId = userId;
        this.assignedTo = assignedTo;
        this.title = title;
        this.description = description;
        this.priority = ((priority != null) && (!priority.isBlank())) ? priority.toUpperCase() : "MEDIUM";
        this.dueDate = dueDate;
        this.completed = completed;
    }

    public Long getId() {

        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {

        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(Long assignedTo) {
        this.assignedTo = assignedTo;
    }

    public String getTitle() {

        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAssignedUsername() {
        return assignedUsername;
    }

    public void setAssignedUsername(String assignedUsername) {
        this.assignedUsername = assignedUsername;
    }

    public String getDescription() {

        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCompleted() {

        return completed;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
