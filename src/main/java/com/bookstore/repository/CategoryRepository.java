package com.bookstore.repository;

import com.bookstore.model.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoryRepository {

    @Autowired
    private JdbcTemplate jdbc;

    private final RowMapper<Category> mapper = (rs, row) -> {
        Category c = new Category();
        c.setId(rs.getInt("id"));
        c.setName(rs.getString("name"));
        c.setDescription(rs.getString("description"));
        c.setImageUrl(rs.getString("image_url"));
        c.setActive(rs.getBoolean("active"));
        if (rs.getTimestamp("created_at") != null)
            c.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return c;
    };

    public List<Category> findAll() {
        return jdbc.query("SELECT * FROM categories ORDER BY name", mapper);
    }

    public List<Category> findAllActive() {
        return jdbc.query("SELECT * FROM categories WHERE active=true ORDER BY name", mapper);
    }

    public Optional<Category> findById(Integer id) {
        List<Category> list = jdbc.query("SELECT * FROM categories WHERE id=?", mapper, id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public int save(Category c) {
        return jdbc.update("INSERT INTO categories (name, description, image_url) VALUES (?,?,?)",
            c.getName(), c.getDescription(), c.getImageUrl());
    }

    public int update(Category c) {
        return jdbc.update("UPDATE categories SET name=?, description=?, image_url=?, active=? WHERE id=?",
            c.getName(), c.getDescription(), c.getImageUrl(), c.isActive(), c.getId());
    }

    public int toggleActive(Integer id) {
        return jdbc.update("UPDATE categories SET active = NOT active WHERE id=?", id);
    }
}
