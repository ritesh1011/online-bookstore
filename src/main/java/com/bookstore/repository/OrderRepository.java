package com.bookstore.repository;

import com.bookstore.model.Order;
import com.bookstore.model.OrderItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepository {

    @Autowired
    private JdbcTemplate jdbc;

    private final RowMapper<Order> orderMapper = (rs, row) -> {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setOrderNumber(rs.getString("order_number"));
        o.setUserId(rs.getLong("user_id"));
        o.setCustomerName(rs.getString("full_name"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        o.setFinalAmount(rs.getBigDecimal("final_amount"));
        o.setStatus(rs.getString("status"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setPaymentStatus(rs.getString("payment_status"));
        o.setShippingAddress(rs.getString("shipping_address"));
        o.setNotes(rs.getString("notes"));
        if (rs.getTimestamp("ordered_at") != null)
            o.setOrderedAt(rs.getTimestamp("ordered_at").toLocalDateTime());
        if (rs.getTimestamp("updated_at") != null)
            o.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return o;
    };

    private final RowMapper<OrderItem> itemMapper = (rs, row) -> {
        OrderItem oi = new OrderItem();
        oi.setId(rs.getLong("id"));
        oi.setOrderId(rs.getLong("order_id"));
        oi.setBookId(rs.getLong("book_id"));
        oi.setBookTitle(rs.getString("title"));
        oi.setBookAuthor(rs.getString("author"));
        oi.setCoverImageUrl(rs.getString("cover_image_url"));
        oi.setQuantity(rs.getInt("quantity"));
        oi.setUnitPrice(rs.getBigDecimal("unit_price"));
        oi.setDiscount(rs.getBigDecimal("discount"));
        oi.setSubtotal(rs.getBigDecimal("subtotal"));
        return oi;
    };

    public long placeOrder(Order order) {
        jdbc.update(
            "INSERT INTO orders (order_number, user_id, total_amount, discount_amount, final_amount, " +
            "status, payment_method, payment_status, shipping_address, notes) VALUES (?,?,?,?,?,?,?,?,?,?)",
            order.getOrderNumber(), order.getUserId(), order.getTotalAmount(), order.getDiscountAmount(),
            order.getFinalAmount(), order.getStatus(), order.getPaymentMethod(), order.getPaymentStatus(),
            order.getShippingAddress(), order.getNotes()
        );
        return jdbc.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
    }

    public int saveOrderItem(OrderItem oi) {
        return jdbc.update(
            "INSERT INTO order_items (order_id, book_id, quantity, unit_price, discount, subtotal) VALUES (?,?,?,?,?,?)",
            oi.getOrderId(), oi.getBookId(), oi.getQuantity(), oi.getUnitPrice(), oi.getDiscount(), oi.getSubtotal()
        );
    }

    public List<Order> findByUser(Long userId) {
        return jdbc.query(
            "SELECT o.*, u.full_name FROM orders o JOIN users u ON o.user_id=u.id " +
            "WHERE o.user_id=? ORDER BY o.ordered_at DESC",
            orderMapper, userId);
    }

    public List<Order> findAll() {
        return jdbc.query(
            "SELECT o.*, u.full_name FROM orders o JOIN users u ON o.user_id=u.id ORDER BY o.ordered_at DESC",
            orderMapper);
    }

    public Optional<Order> findById(Long orderId) {
        List<Order> list = jdbc.query(
            "SELECT o.*, u.full_name FROM orders o JOIN users u ON o.user_id=u.id WHERE o.id=?",
            orderMapper, orderId);
        if (list.isEmpty()) return Optional.empty();
        Order order = list.get(0);
        order.setItems(findItems(orderId));
        return Optional.of(order);
    }

    public List<OrderItem> findItems(Long orderId) {
        return jdbc.query(
            "SELECT oi.*, b.title, b.author, b.cover_image_url FROM order_items oi " +
            "JOIN books b ON oi.book_id=b.id WHERE oi.order_id=?",
            itemMapper, orderId);
    }

    public int updateStatus(Long orderId, String status) {
        return jdbc.update("UPDATE orders SET status=?, updated_at=NOW() WHERE id=?", status, orderId);
    }

    public int countAll() {
        Integer c = jdbc.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);
        return c == null ? 0 : c;
    }

    public java.math.BigDecimal totalRevenue() {
        java.math.BigDecimal r = jdbc.queryForObject(
            "SELECT COALESCE(SUM(final_amount),0) FROM orders WHERE status NOT IN ('CANCELLED')",
            java.math.BigDecimal.class);
        return r == null ? java.math.BigDecimal.ZERO : r;
    }
}
