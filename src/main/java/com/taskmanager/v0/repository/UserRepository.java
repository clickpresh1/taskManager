package com.taskmanager.v0.repository;

import com.taskmanager.v0.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> rowMapper = (rs, rowNum) -> new User(
            rs.getLong("id"),
            rs.getString("username"),
            rs.getString("email"),
            rs.getString("passwordHash"),
            rs.getString("role")
    );

    public User saveUser(User user) {
        if (user.getId() == null) {
            String sql = "INSERT INTO users (username, email, passwordHash, role) VALUES (?, ?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, user.getUsername());
                ps.setString(2, user.getEmail());
                ps.setString(3, user.getPasswordHash());
                ps.setString(4, user.getRole());

                return ps;
            }, keyHolder);

            if (keyHolder.getKey() != null) {
                user.setId(keyHolder.getKey().longValue());
            }
        } else {
            String sql = "UPDATE Users SET username = ?, email = ?, passwordHash = ?, role = ?, WHERE id = ?";
            jdbcTemplate.update(sql, user.getUsername(), user.getEmail(), user.getPasswordHash(), user.getRole(), user.getId());
        }

        return user;
    }

    public User findUserById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";

        return jdbcTemplate.query(sql, rowMapper, id).stream().findFirst().orElse(null);
    }

    public User findUserbyUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";

        return jdbcTemplate.query(sql, rowMapper, username).stream().findFirst().orElse(null);
    }

    public User findUserbyEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";

        return jdbcTemplate.query(sql, rowMapper, email).stream().findFirst().orElse(null);
    }

    public List<User> findAllUsers() {
        String sql = "SELECT * FROM users";

        return jdbcTemplate.query(sql, rowMapper);
    }

    public int deleteUserById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";

        return jdbcTemplate.update(sql, id);
    }

    public int deleteUserByUsername(String username) {
        String sql = "DELETE FROM users WHERE username = ?";

        return jdbcTemplate.update(sql, username);
    }

    public int deleteUserByEmail(String email) {
        String sql = "DELETE FROM users WHERE email = ?";

        return jdbcTemplate.update(sql, email);
    }
}
