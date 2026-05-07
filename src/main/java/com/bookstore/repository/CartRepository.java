package com.bookstore.repository;

import com.bookstore.model.CartItem;
import com.bookstore.model.Order;
import com.bookstore.model.OrderItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public class CartRepository {

    @Autowired
    private JdbcTemplate jdbc;

    private final RowMapper<CartItem> cartMapper = (rs, row) -> {
        CartItem ci = new CartItem();
        ci.setId(rs.getLong("id"));
        ci.setUserId(rs.getLong("user_id"));
        ci.setBookId(rs.getLong("book_id"));
        ci.setBookTitle(rs.getString("title"));
        ci.setBookAuthor(rs.getString("author"));
        ci.setCoverImageUrl(rs.getString("cover_image_url"));
        ci.setQuantity(rs.getInt("quantity"));
        BigDecimal price = rs.getBigDecimal("price");
        BigDecimal disc  = rs.getBigDecimal("discount_pct");
        if (disc != null && disc.compareTo(BigDecimal.ZERO) > 0) {
            price = price.subtract(price.multiply(disc).divide(BigDecimal.valueOf(100)));
        }
        ci.setUnitPrice(price.setScale(2, java.math.RoundingMode.HALF_UP));
        if (rs.getTimestamp("added_at") != null)
            ci.setAddedAt(rs.getTimestamp("added_at").toLocalDateTime());
        return ci;
    };

    public List<CartItem> findByUser(Long userId) {
        return jdbc.query(
            "SELECT ci.*, b.title, b.author, b.cover_image_url, b.price, b.discount_pct " +
            "FROM cart_items ci JOIN books b ON ci.book_id=b.id WHERE ci.user_id=?",
            cartMapper, userId);
    }

    public int addOrUpdate(Long userId, Long bookId, int quantity) {
        Integer exists = jdbc.queryForObject(
            "SELECT COUNT(*) FROM cart_items WHERE user_id=? AND book_id=?", Integer.class, userId, bookId);
        if (exists != null && exists > 0) {
            return jdbc.update("UPDATE cart_items SET quantity=quantity+? WHERE user_id=? AND book_id=?",
                quantity, userId, bookId);
        }
        return jdbc.update("INSERT INTO cart_items (user_id, book_id, quantity) VALUES (?,?,?)",
            userId, bookId, quantity);
    }

    public int updateQuantity(Long userId, Long bookId, int quantity) {
        return jdbc.update("UPDATE cart_items SET quantity=? WHERE user_id=? AND book_id=?",
            quantity, userId, bookId);
    }

    public int remove(Long userId, Long bookId) {
        return jdbc.update("DELETE FROM cart_items WHERE user_id=? AND book_id=?", userId, bookId);
    }

    public int clearCart(Long userId) {
        return jdbc.update("DELETE FROM cart_items WHERE user_id=?", userId);
    }

    public int countItems(Long userId) {
        Integer c = jdbc.queryForObject(
            "SELECT COALESCE(SUM(quantity),0) FROM cart_items WHERE user_id=?", Integer.class, userId);
        return c == null ? 0 : c;
    }
}
