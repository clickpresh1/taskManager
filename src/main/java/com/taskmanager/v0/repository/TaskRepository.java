package com.taskmanager.v0.repository;

import com.taskmanager.v0.model.Task;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TaskRepository {
    private final JdbcTemplate jdbcTemplate;

    public TaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Task> rowMapper = (rs, rowNum) -> new Task(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getBoolean("completed")
    );

    public Task saveTask(Task task) {
        if (task.getId() == null) {
            String sql = "INSERT INTO tasks (title, description, completed) VALUES (?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();

            PreparedStatementCreator psc = connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, task.getTitle());
                ps.setString(2, task.getDescription());
                ps.setBoolean(3, task.isCompleted());

                return ps;
            };

            jdbcTemplate.update(psc, keyHolder);

            if (keyHolder.getKey() != null) {
                task.setId(keyHolder.getKey().longValue());
            }
        } else {
            String sql = "UPDATE tasks SET title = ?, description = ?, completed = ? WHERE id = ?";
            jdbcTemplate.update(sql, task.getTitle(), task.getDescription(), task.isCompleted(), task.getId());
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

    public List<Task> findAll() {
        String sql = "SELECT * FROM tasks";

        return jdbcTemplate.query(sql, rowMapper);
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        jdbcTemplate.update(sql, id);
    }





//    private final Map<Long, Task> database = new ConcurrentHashMap<>();
//    private final AtomicLong idCnt = new AtomicLong(1);
//
//    public Task saveTask(Task task) {
//        if (task.getId() == null) {
//            task.setId(idCnt.getAndIncrement());
//        }
//
//        database.put(task.getId(), task);
//
//        return task;
//    }
//
//    public Task findById(Long id) {
//
//        return database.get(id);
//    }
//
//    public List<Task> findAll() {
//
//        return new ArrayList<>(database.values());
//    }
//
//    public void deleteById(Long id) {
//        database.remove(id);
//    }
}
