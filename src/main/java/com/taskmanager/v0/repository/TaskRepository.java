package com.taskmanager.v0.repository;

import com.taskmanager.v0.model.Task;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class TaskRepository {
    private final JdbcTemplate jdbcTemplate;

    public TaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Task> rowMapper = (rs, rowNum) -> new Task(
            rs.getLong("id"),
            rs.getLong("userId"),
            rs.getObject("assignedTo", Long.class),
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("priority"),
            rs.getDate("dueDate") != null ? rs.getDate("dueDate").toLocalDate() : null,
            rs.getBoolean("completed")
    );

    public Task saveTask(Task task) {
        if (task.getAssignedTo() == null) {
            task.setAssignedTo(task.getUserId());
        }

        if ((task.getPriority() == null) || (task.getPriority().isBlank())) {
            task.setPriority("MEDIUM");
        }
        if (task.getId() == null) {
            String sql = "INSERT INTO tasks (userId, assignedTo, title, description, priority, dueDate, completed) VALUES (?, ?, ?, ?, ?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();

            PreparedStatementCreator psc = connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setLong(1, task.getUserId());
                ps.setObject(2, task.getAssignedTo());
                ps.setString(3, task.getTitle());
                ps.setString(4, task.getDescription());
                ps.setString(5, task.getPriority().toUpperCase());
                ps.setDate(6, task.getDueDate() != null ? Date.valueOf(task.getDueDate()) : null);
                ps.setBoolean(7, task.isCompleted());

                return ps;
            };

            jdbcTemplate.update(psc, keyHolder);

            if (keyHolder.getKey() != null) {
                task.setId(keyHolder.getKey().longValue());
            }
        } else {
            String sql = "UPDATE tasks SET userId = ?, assignedTo = ?, title = ?, description = ?, priority = ?, dueDate = ?, completed = ? WHERE id = ?";
            jdbcTemplate.update(sql, task.getUserId(), task.getAssignedTo(), task.getTitle(), task.getDescription(),
                    task.getPriority().toUpperCase(),
                    task.getDueDate() != null ? Date.valueOf(task.getDueDate()) : null,
                    task.isCompleted(), task.getId());
        }

        return task;
    }

    public Task findById(Long id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";

        return jdbcTemplate.query(sql, rowMapper, id)
                .stream()
                .findFirst()
                .orElse(null);
    }

    public List<Task> findByCompleted(boolean completed) {
        String sql = "SELECT * FROM tasks WHERE completed = ?";

        return jdbcTemplate.query(sql, rowMapper, completed);
    }

    public List<Task> findTasksByUserId(Long userId) {
        String sql = "SELECT * FROM tasks WHERE userId = ? OR assignedTo = ?";

        return jdbcTemplate.query(sql, rowMapper, userId, userId);
    }

    public List<Task> findAll() {
        String sql = "SELECT * FROM tasks";

        return jdbcTemplate.query(sql, rowMapper);
    }

    public int deleteById(Long id) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        return jdbcTemplate.update(sql, id);
    }
}