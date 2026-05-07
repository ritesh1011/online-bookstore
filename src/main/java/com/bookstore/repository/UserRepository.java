package com.bookstore.repository;

import com.bookstore.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class UserRepository {

    @Autowired
    private JdbcTemplate jdbc;

    private final RowMapper<User> userMapper = (rs, row) -> {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setUsername(rs.getString("username"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setFullName(rs.getString("full_name"));
        u.setPhone(rs.getString("phone"));
        u.setAddress(rs.getString("address"));
        u.setRole(rs.getString("role"));
        u.setActive(rs.getBoolean("active"));
        if (rs.getTimestamp("created_at") != null)
            u.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return u;
    };

    public Optional<User> findByUsername(String username) {
        List<User> users = jdbc.query(
            "SELECT * FROM users WHERE username = ?", userMapper, username);
        return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
    }

    public Optional<User> findByEmail(String email) {
        List<User> users = jdbc.query(
            "SELECT * FROM users WHERE email = ?", userMapper, email);
        return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
    }

    public Optional<User> findById(Long id) {
        List<User> users = jdbc.query(
            "SELECT * FROM users WHERE id = ?", userMapper, id);
        return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
    }

    public List<User> findAll() {
        return jdbc.query("SELECT * FROM users ORDER BY created_at DESC", userMapper);
    }

    public int save(User user) {
        return jdbc.update(
            "INSERT INTO users (username, email, password, full_name, phone, address, role) VALUES (?,?,?,?,?,?,?)",
            user.getUsername(), user.getEmail(), user.getPassword(),
            user.getFullName(), user.getPhone(), user.getAddress(), user.getRole()
        );
    }

    public int update(User user) {
        return jdbc.update(
            "UPDATE users SET full_name=?, phone=?, address=?, email=?, updated_at=NOW() WHERE id=?",
            user.getFullName(), user.getPhone(), user.getAddress(), user.getEmail(), user.getId()
        );
    }

    public int updatePassword(Long userId, String hashedPassword) {
        return jdbc.update(
            "UPDATE users SET password=?, updated_at=NOW() WHERE id=?", hashedPassword, userId);
    }

    public int toggleActive(Long userId) {
        return jdbc.update("UPDATE users SET active = NOT active WHERE id = ?", userId);
    }

    public boolean existsByUsername(String username) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM users WHERE username = ?", Integer.class, username);
        return count != null && count > 0;
    }

    public boolean existsByEmail(String email) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM users WHERE email = ?", Integer.class, email);
        return count != null && count > 0;
    }

    public int count() {
        Integer c = jdbc.queryForObject("SELECT COUNT(*) FROM users WHERE role='CUSTOMER'", Integer.class);
        return c == null ? 0 : c;
    }
}
