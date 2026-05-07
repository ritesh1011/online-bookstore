package com.bookstore.controller;

import com.bookstore.model.User;
import com.bookstore.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired private UserService userService;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required=false) String error,
                            @RequestParam(required=false) String expired,
                            @RequestParam(required=false) String logout,
                            Model model) {
        if (error   != null) model.addAttribute("error",   "Invalid username or password.");
        if (expired != null) model.addAttribute("error",   "Session expired. Please log in again.");
        if (logout  != null) model.addAttribute("success", "You have been logged out.");
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute User user,
                           @RequestParam String confirmPassword,
                           Model model,
                           RedirectAttributes ra) {
        // Validations
        if (user.getUsername() == null || user.getUsername().length() < 3) {
            model.addAttribute("error", "Username must be at least 3 characters.");
            model.addAttribute("user", user);
            return "auth/register";
        }
        if (!user.getUsername().matches("[a-zA-Z0-9_]+")) {
            model.addAttribute("error", "Username can only contain letters, numbers, underscore.");
            model.addAttribute("user", user);
            return "auth/register";
        }
        if (user.getPassword() == null || user.getPassword().length() < 8) {
            model.addAttribute("error", "Password must be at least 8 characters.");
            model.addAttribute("user", user);
            return "auth/register";
        }
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match.");
            model.addAttribute("user", user);
            return "auth/register";
        }
        if (user.getFullName() == null || user.getFullName().isBlank()) {
            model.addAttribute("error", "Full name is required.");
            model.addAttribute("user", user);
            return "auth/register";
        }

        String err = userService.register(user);
        if (err != null) {
            model.addAttribute("error", err);
            model.addAttribute("user", user);
            return "auth/register";
        }

        ra.addFlashAttribute("success", "Registration successful! Please log in.");
        return "redirect:/auth/login";
    }
}
