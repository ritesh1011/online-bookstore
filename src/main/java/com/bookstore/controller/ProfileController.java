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
@RequestMapping("/profile")
public class ProfileController {

    @Autowired private UserService  userService;
    @Autowired private OrderService orderService;

    @GetMapping
    public String profile(Authentication auth, Model model) {
        User u = userService.findByUsername(auth.getName()).orElseThrow();
        model.addAttribute("user",      u);
        model.addAttribute("cartCount", orderService.cartCount(u.getId()));
        return "user/profile";
    }

    @PostMapping("/update")
    public String update(@ModelAttribute User updated, Authentication auth, RedirectAttributes ra) {
        User u = userService.findByUsername(auth.getName()).orElseThrow();
        updated.setId(u.getId());
        String err = userService.updateProfile(updated);
        if (err != null) ra.addFlashAttribute("error", err);
        else             ra.addFlashAttribute("success", "Profile updated successfully.");
        return "redirect:/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 Authentication auth,
                                 RedirectAttributes ra) {
        if (!newPassword.equals(confirmPassword)) {
            ra.addFlashAttribute("pwError", "New passwords do not match.");
            return "redirect:/profile";
        }
        User u = userService.findByUsername(auth.getName()).orElseThrow();
        String err = userService.changePassword(u.getId(), currentPassword, newPassword);
        if (err != null) ra.addFlashAttribute("pwError", err);
        else             ra.addFlashAttribute("pwSuccess", "Password changed successfully.");
        return "redirect:/profile";
    }
}
