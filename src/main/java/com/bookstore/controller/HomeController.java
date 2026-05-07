package com.bookstore.controller;

import com.bookstore.service.BookService;
import com.bookstore.service.OrderService;
import com.bookstore.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {

    @Autowired private BookService bookService;
    @Autowired private OrderService orderService;
    @Autowired private UserService userService;

    @GetMapping("/")
    public String home(Model model, Authentication auth) {
        model.addAttribute("featuredBooks",   bookService.getFeatured(8));
        model.addAttribute("categories",      bookService.getActiveCategories());
        model.addAttribute("newArrivals",     bookService.getAllBooks().stream().limit(4).toList());
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            userService.findByUsername(auth.getName()).ifPresent(u ->
                model.addAttribute("cartCount", orderService.cartCount(u.getId())));
        }
        return "index";
    }

    @GetMapping("/books")
    public String books(@RequestParam(required=false) String q,
                        @RequestParam(required=false) Integer catId,
                        @RequestParam(required=false) String sort,
                        Model model, Authentication auth) {
        model.addAttribute("books",      bookService.search(q, catId, sort));
        model.addAttribute("categories", bookService.getActiveCategories());
        model.addAttribute("q",      q);
        model.addAttribute("catId",  catId);
        model.addAttribute("sort",   sort);
        addCartCount(model, auth);
        return "books/list";
    }

    @GetMapping("/books/{id}")
    public String bookDetail(@PathVariable Long id, Model model, Authentication auth) {
        return bookService.getById(id).map(book -> {
            model.addAttribute("book",         book);
            model.addAttribute("relatedBooks", bookService.getRelated(id, book.getCategoryId(), 4));
            addCartCount(model, auth);
            return "books/detail";
        }).orElse("redirect:/books");
    }

    @GetMapping("/search")
    public String search(@RequestParam String q, Model model, Authentication auth) {
        return "redirect:/books?q=" + q;
    }

    private void addCartCount(Model model, Authentication auth) {
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            userService.findByUsername(auth.getName()).ifPresent(u ->
                model.addAttribute("cartCount", orderService.cartCount(u.getId())));
        }
    }
}
