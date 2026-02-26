package com.admission.crm.controller;

import com.admission.crm.entity.User;
import com.admission.crm.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ✅ REGISTER PAGE
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    // ✅ LOGIN PAGE (Added Here)
    @GetMapping("/login-form")
    public String loginPage() {
        return "login-form";
    }

    // ✅ REGISTER PROCESS
    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user,
                               @RequestParam String confirmPassword,
                               Model model,
                               RedirectAttributes redirectAttributes) {

        // Validate password match
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Passwords do not match!");
            model.addAttribute("user", user);
            return "register";  // ✅ removed public/
        }

        // Check username exists
        if (userRepo.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Username already exists!");
            model.addAttribute("user", user);
            return "register";  // ✅ removed public/
        }

        // Check email exists
        if (userRepo.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "Email already registered!");
            model.addAttribute("user", user);
            return "register";  // ✅ removed public/
        }

        // Encode password
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);

        userRepo.save(user);

        redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
        return "redirect:/login-form";
    }
}