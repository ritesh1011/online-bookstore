package com.bookstore.controller;

import com.bookstore.model.CartItem;
import com.bookstore.model.User;
import com.bookstore.service.OrderService;
import com.bookstore.service.UserService;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired private OrderService orderService;
    @Autowired private UserService  userService;

    private User getUser(Authentication auth) {
        return userService.findByUsername(auth.getName()).orElseThrow();
    }

    @GetMapping
public String viewCart(Authentication auth, Model model) {

    User u = getUser(auth);

    var cartItems = orderService.getCart(u.getId());

    model.addAttribute("cartItems", cartItems);
    model.addAttribute("cartCount", orderService.cartCount(u.getId()));

    BigDecimal subtotal = cartItems.stream()
            .map(CartItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    model.addAttribute("subtotal", subtotal);

    return "user/cart";
}
    @PostMapping("/add")
    public String addToCart(@RequestParam Long bookId,
                            @RequestParam(defaultValue="1") int quantity,
                            Authentication auth,
                            RedirectAttributes ra) {
        User u = getUser(auth);
        String err = orderService.addToCart(u.getId(), bookId, quantity);
        if (err != null) ra.addFlashAttribute("error", err);
        else             ra.addFlashAttribute("success", "Added to cart!");
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/update")
    public String updateCart(@RequestParam Long bookId,
                             @RequestParam int quantity,
                             Authentication auth) {
        User u = getUser(auth);
        orderService.updateCart(u.getId(), bookId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long bookId, Authentication auth) {
        User u = getUser(auth);
        orderService.removeFromCart(u.getId(), bookId);
        return "redirect:/cart";
    }
}
