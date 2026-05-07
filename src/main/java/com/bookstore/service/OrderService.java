package com.bookstore.service;

import com.bookstore.model.*;
import com.bookstore.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired private OrderRepository orderRepo;
    @Autowired private CartRepository  cartRepo;
    @Autowired private BookRepository  bookRepo;

    public List<CartItem> getCart(Long userId) { return cartRepo.findByUser(userId); }
    public int cartCount(Long userId)          { return cartRepo.countItems(userId); }

    public String addToCart(Long userId, Long bookId, int quantity) {
        Optional<Book> opt = bookRepo.findById(bookId);
        if (opt.isEmpty()) return "Book not found";
        if (opt.get().getStockQuantity() < quantity) return "Insufficient stock";
        cartRepo.addOrUpdate(userId, bookId, quantity);
        return null;
    }

    public void updateCart(Long userId, Long bookId, int qty) {
        if (qty <= 0) cartRepo.remove(userId, bookId);
        else          cartRepo.updateQuantity(userId, bookId, qty);
    }

    public void removeFromCart(Long userId, Long bookId) { cartRepo.remove(userId, bookId); }

    @Transactional
    public String placeOrder(Long userId, String shippingAddress, String paymentMethod, String notes) {
        List<CartItem> items = cartRepo.findByUser(userId);
        if (items.isEmpty()) return "Cart is empty";

        BigDecimal total = items.stream()
            .map(CartItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Validate stock
        for (CartItem ci : items) {
            Optional<Book> bOpt = bookRepo.findById(ci.getBookId());
            if (bOpt.isEmpty() || bOpt.get().getStockQuantity() < ci.getQuantity())
                return "Insufficient stock for: " + ci.getBookTitle();
        }

        String orderNum = "ORD-" +
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
            "-" + String.format("%04d", (int)(Math.random() * 9000) + 1000);

        Order order = new Order();
        order.setOrderNumber(orderNum);
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setFinalAmount(total);
        order.setStatus("PENDING");
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus("COD".equals(paymentMethod) ? "PENDING" : "PAID");
        order.setShippingAddress(shippingAddress);
        order.setNotes(notes);

        long orderId = orderRepo.placeOrder(order);

        for (CartItem ci : items) {
            OrderItem oi = new OrderItem();
            oi.setOrderId(orderId);
            oi.setBookId(ci.getBookId());
            oi.setQuantity(ci.getQuantity());
            oi.setUnitPrice(ci.getUnitPrice());
            oi.setDiscount(BigDecimal.ZERO);
            oi.setSubtotal(ci.getSubtotal());
            orderRepo.saveOrderItem(oi);
            // Reduce stock
            Book b = bookRepo.findById(ci.getBookId()).get();
            bookRepo.updateStock(ci.getBookId(), b.getStockQuantity() - ci.getQuantity());
        }

        cartRepo.clearCart(userId);
        return null; // success
    }

    public List<Order> getUserOrders(Long userId) { return orderRepo.findByUser(userId); }
    public List<Order> getAllOrders()              { return orderRepo.findAll(); }
    public Optional<Order> getOrderById(Long id)  { return orderRepo.findById(id); }

    public void updateStatus(Long orderId, String status) {
        orderRepo.updateStatus(orderId, status);
    }

    public int orderCount()          { return orderRepo.countAll(); }
    public BigDecimal totalRevenue() { return orderRepo.totalRevenue(); }
}
