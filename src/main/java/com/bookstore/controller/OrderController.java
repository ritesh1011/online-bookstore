package com.bookstore.controller;

import com.bookstore.model.User;
import com.bookstore.service.OrderService;
import com.bookstore.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/orders")
public class OrderController {

    @Autowired private OrderService orderService;
    @Autowired private UserService  userService;

    private User getUser(Authentication auth) {
        return userService.findByUsername(auth.getName()).orElseThrow();
    }

    @GetMapping("/checkout")
    public String checkout(Authentication auth, Model model) {
        User u = getUser(auth);
        model.addAttribute("cartItems", orderService.getCart(u.getId()));
        model.addAttribute("cartCount", orderService.cartCount(u.getId()));
        model.addAttribute("user", u);
        return "user/checkout";
    }

    @PostMapping("/place")
    public String placeOrder(@RequestParam String shippingAddress,
                             @RequestParam String paymentMethod,
                             @RequestParam(required=false) String notes,
                             Authentication auth,
                             RedirectAttributes ra) {
        User u = getUser(auth);
        if (shippingAddress.isBlank()) {
            ra.addFlashAttribute("error", "Shipping address is required.");
            return "redirect:/orders/checkout";
        }
        String err = orderService.placeOrder(u.getId(), shippingAddress, paymentMethod, notes);
        if (err != null) {
            ra.addFlashAttribute("error", err);
            return "redirect:/orders/checkout";
        }
        ra.addFlashAttribute("success", "Order placed successfully!");
        return "redirect:/orders/my";
    }

    @GetMapping("/my")
    public String myOrders(Authentication auth, Model model) {
        User u = getUser(auth);
        model.addAttribute("orders",    orderService.getUserOrders(u.getId()));
        model.addAttribute("cartCount", orderService.cartCount(u.getId()));
        return "user/orders";
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id, Authentication auth, Model model) {
        User u = getUser(auth);
        return orderService.getOrderById(id).filter(o -> o.getUserId().equals(u.getId())).map(o -> {
            model.addAttribute("order",     o);
            model.addAttribute("cartCount", orderService.cartCount(u.getId()));
            return "user/order-detail";
        }).orElse("redirect:/orders/my");
    }
}
