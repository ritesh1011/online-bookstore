package com.bookstore.repository;

import com.bookstore.model.Book;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class BookRepository {

    @Autowired
    private JdbcTemplate jdbc;

    private final RowMapper<Book> bookMapper = (rs, row) -> {
        Book b = new Book();
        b.setId(rs.getLong("id"));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setIsbn(rs.getString("isbn"));
        b.setCategoryId(rs.getInt("category_id"));
        b.setCategoryName(rs.getString("category_name"));
        b.setDescription(rs.getString("description"));
        b.setPrice(rs.getBigDecimal("price"));
        b.setDiscountPct(rs.getBigDecimal("discount_pct"));
        b.setStockQuantity(rs.getInt("stock_quantity"));
        b.setCoverImageUrl(rs.getString("cover_image_url"));
        b.setPublisher(rs.getString("publisher"));
        b.setPublishYear(rs.getInt("publish_year") == 0 ? null : rs.getInt("publish_year"));
        b.setLanguage(rs.getString("language"));
        b.setPages(rs.getInt("pages") == 0 ? null : rs.getInt("pages"));
        BigDecimal rating = rs.getBigDecimal("rating");
        b.setRating(rating == null ? BigDecimal.ZERO : rating);
        b.setActive(rs.getBoolean("active"));
        if (rs.getTimestamp("created_at") != null)
            b.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return b;
    };

    private static final String BASE_QUERY =
        "SELECT b.*, c.name AS category_name FROM books b " +
        "LEFT JOIN categories c ON b.category_id = c.id ";

    public List<Book> findAll() {
        return jdbc.query(BASE_QUERY + "WHERE b.active=true ORDER BY b.created_at DESC", bookMapper);
    }

    public List<Book> findAllForAdmin() {
        return jdbc.query(BASE_QUERY + "ORDER BY b.created_at DESC", bookMapper);
    }

    public Optional<Book> findById(Long id) {
        List<Book> list = jdbc.query(BASE_QUERY + "WHERE b.id=?", bookMapper, id);
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }

    public List<Book> findByCategory(Integer categoryId) {
        return jdbc.query(BASE_QUERY + "WHERE b.active=true AND b.category_id=? ORDER BY b.title", bookMapper, categoryId);
    }

    public List<Book> search(String keyword, Integer categoryId, String sortBy) {
        StringBuilder sql = new StringBuilder(BASE_QUERY + "WHERE b.active=true ");
        List<Object> params = new java.util.ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (b.title LIKE ? OR b.author LIKE ? OR b.isbn LIKE ?) ");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw); params.add(kw); params.add(kw);
        }
        if (categoryId != null && categoryId > 0) {
            sql.append("AND b.category_id=? ");
            params.add(categoryId);
        }

        sql.append("ORDER BY ");
        switch (sortBy != null ? sortBy : "newest") {
            case "price_asc"  -> sql.append("b.price ASC ");
            case "price_desc" -> sql.append("b.price DESC ");
            case "title"      -> sql.append("b.title ASC ");
            case "rating"     -> sql.append("b.rating DESC ");
            default           -> sql.append("b.created_at DESC ");
        }

        return jdbc.query(sql.toString(), bookMapper, params.toArray());
    }

    public List<Book> findFeatured(int limit) {
        return jdbc.query(BASE_QUERY + "WHERE b.active=true AND b.stock_quantity > 0 " +
                          "ORDER BY b.rating DESC, b.created_at DESC LIMIT ?", bookMapper, limit);
    }

    public List<Book> findRelated(Long bookId, Integer categoryId, int limit) {
        return jdbc.query(BASE_QUERY +
            "WHERE b.active=true AND b.id<>? AND b.category_id=? LIMIT ?",
            bookMapper, bookId, categoryId, limit);
    }

    public long save(Book b) {
        jdbc.update(
            "INSERT INTO books (title, author, isbn, category_id, description, price, discount_pct, " +
            "stock_quantity, cover_image_url, publisher, publish_year, language, pages) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)",
            b.getTitle(), b.getAuthor(), b.getIsbn(), b.getCategoryId(), b.getDescription(),
            b.getPrice(), b.getDiscountPct(), b.getStockQuantity(), b.getCoverImageUrl(),
            b.getPublisher(), b.getPublishYear(), b.getLanguage(), b.getPages()
        );
        return jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    public int update(Book b) {
        return jdbc.update(
            "UPDATE books SET title=?, author=?, isbn=?, category_id=?, description=?, price=?, " +
            "discount_pct=?, stock_quantity=?, cover_image_url=?, publisher=?, publish_year=?, " +
            "language=?, pages=?, active=?, updated_at=NOW() WHERE id=?",
            b.getTitle(), b.getAuthor(), b.getIsbn(), b.getCategoryId(), b.getDescription(),
            b.getPrice(), b.getDiscountPct(), b.getStockQuantity(), b.getCoverImageUrl(),
            b.getPublisher(), b.getPublishYear(), b.getLanguage(), b.getPages(), b.isActive(), b.getId()
        );
    }

    public int updateStock(Long bookId, int newQty) {
        return jdbc.update("UPDATE books SET stock_quantity=? WHERE id=?", newQty, bookId);
    }

    public int toggleActive(Long bookId) {
        return jdbc.update("UPDATE books SET active = NOT active WHERE id=?", bookId);
    }

    public int count() {
        Integer c = jdbc.queryForObject("SELECT COUNT(*) FROM books WHERE active=true", Integer.class);
        return c == null ? 0 : c;
    }
}
