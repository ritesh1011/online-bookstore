package com.bookstore.service;

import com.bookstore.model.User;
import com.bookstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired private UserRepository userRepo;
    @Autowired private PasswordEncoder passwordEncoder;

    public Optional<User> findByUsername(String username) { return userRepo.findByUsername(username); }
    public Optional<User> findById(Long id)               { return userRepo.findById(id); }
    public List<User> getAllUsers()                        { return userRepo.findAll(); }
    public int customerCount()                            { return userRepo.count(); }

    public String register(User user) {
        if (userRepo.existsByUsername(user.getUsername()))
            return "Username already taken";
        if (userRepo.existsByEmail(user.getEmail()))
            return "Email already registered";
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("CUSTOMER");
        user.setActive(true);
        userRepo.save(user);
        return null; // null = success
    }

    public String updateProfile(User user) {
        Optional<User> existing = userRepo.findByEmail(user.getEmail());
        if (existing.isPresent() && !existing.get().getId().equals(user.getId()))
            return "Email already used by another account";
        userRepo.update(user);
        return null;
    }

    public String changePassword(Long userId, String currentRaw, String newRaw) {
        User user = userRepo.findById(userId).orElseThrow();
        if (!passwordEncoder.matches(currentRaw, user.getPassword()))
            return "Current password is incorrect";
        if (newRaw.length() < 8)
            return "New password must be at least 8 characters";
        userRepo.updatePassword(userId, passwordEncoder.encode(newRaw));
        return null;
    }

    public void toggleUser(Long userId) { userRepo.toggleActive(userId); }
}
