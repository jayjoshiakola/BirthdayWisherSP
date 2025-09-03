package com.birthdaywisher.controller;

import com.birthdaywisher.model.User;
import com.birthdaywisher.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.security.Principal;

@Controller
public class AuthController {
    @Autowired
    private UserService userService;

    @GetMapping("/register")
    public String showRegisterForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(User user, Model model) {
        userService.save(user);
        model.addAttribute("message", "Registration successful!");
        return "login";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @GetMapping("/")
    public String home(Principal principal) {
        System.out.println("Home endpoint called. Principal: " + (principal != null ? principal.getName() : "null"));
        if (principal != null) {
            // User is authenticated, redirect to contacts
            System.out.println("Redirecting authenticated user to contacts");
            return "redirect:/contacts";
        } else {
            // User is not authenticated, redirect to login
            System.out.println("Redirecting unauthenticated user to login");
            return "redirect:/login";
        }
    }
    
    @GetMapping("/admin")
    public String admin() {
        return "admin";
    }
}
