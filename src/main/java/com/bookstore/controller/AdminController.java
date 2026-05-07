package com.bookstore.controller;

import com.bookstore.model.*;
import com.bookstore.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private BookService  bookService;
    @Autowired private UserService  userService;
    @Autowired private OrderService orderService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("totalBooks",    bookService.bookCount());
        model.addAttribute("totalOrders",   orderService.orderCount());
        model.addAttribute("totalCustomers",userService.customerCount());
        model.addAttribute("totalRevenue",  orderService.totalRevenue());
        model.addAttribute("recentOrders",  orderService.getAllOrders().stream().limit(5).toList());
        return "admin/dashboard";
    }

    // ── BOOKS ──────────────────────────────────────────────────────
    @GetMapping("/books")
    public String books(Model model) {
        model.addAttribute("books",      bookService.getAllBooksForAdmin());
        model.addAttribute("categories", bookService.getAllCategories());
        return "admin/books";
    }

    @GetMapping("/books/add")
    public String addBookForm(Model model) {
        model.addAttribute("book",       new Book());
        model.addAttribute("categories", bookService.getAllCategories());
        return "admin/book-form";
    }

    @PostMapping("/books/add")
    public String addBook(@ModelAttribute Book book, RedirectAttributes ra) {
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            ra.addFlashAttribute("error", "Book title is required.");
            return "redirect:/admin/books/add";
        }
        bookService.addBook(book);
        ra.addFlashAttribute("success", "Book added successfully.");
        return "redirect:/admin/books";
    }

    @GetMapping("/books/edit/{id}")
    public String editBookForm(@PathVariable Long id, Model model) {
        return bookService.getById(id).map(book -> {
            model.addAttribute("book",       book);
            model.addAttribute("categories", bookService.getAllCategories());
            return "admin/book-form";
        }).orElse("redirect:/admin/books");
    }

    @PostMapping("/books/edit/{id}")
    public String editBook(@PathVariable Long id,
                           @ModelAttribute Book book,
                           RedirectAttributes ra) {
        book.setId(id);
        bookService.updateBook(book);
        ra.addFlashAttribute("success", "Book updated.");
        return "redirect:/admin/books";
    }

    @PostMapping("/books/toggle/{id}")
    public String toggleBook(@PathVariable Long id, RedirectAttributes ra) {
        bookService.toggleBook(id);
        ra.addFlashAttribute("success", "Book status updated.");
        return "redirect:/admin/books";
    }

    // ── CATEGORIES ────────────────────────────────────────────────
    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("categories", bookService.getAllCategories());
        return "admin/categories";
    }

    @PostMapping("/categories/add")
    public String addCategory(@ModelAttribute Category cat, RedirectAttributes ra) {
        bookService.addCategory(cat);
        ra.addFlashAttribute("success", "Category added.");
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/toggle/{id}")
    public String toggleCategory(@PathVariable Integer id, RedirectAttributes ra) {
        bookService.toggleCategory(id);
        ra.addFlashAttribute("success", "Category status updated.");
        return "redirect:/admin/categories";
    }

    // ── ORDERS ────────────────────────────────────────────────────
    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin/orders";
    }

    @GetMapping("/orders/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        return orderService.getOrderById(id).map(o -> {
            model.addAttribute("order", o);
            return "admin/order-detail";
        }).orElse("redirect:/admin/orders");
    }

    @PostMapping("/orders/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam String status,
                               RedirectAttributes ra) {
        orderService.updateStatus(id, status);
        ra.addFlashAttribute("success", "Order status updated.");
        return "redirect:/admin/orders/" + id;
    }

    // ── USERS ─────────────────────────────────────────────────────
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    @PostMapping("/users/toggle/{id}")
    public String toggleUser(@PathVariable Long id, RedirectAttributes ra) {
        userService.toggleUser(id);
        ra.addFlashAttribute("success", "User status updated.");
        return "redirect:/admin/users";
    }
}
