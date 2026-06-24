package com.tillypos.controller;

import com.tillypos.model.User;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String home() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User) {
            return "redirect:/register";
        }
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        User user = getCurrentUser();
        if (user != null) {
            model.addAttribute("currentUser", user.getName());
            model.addAttribute("isOwner", "owner".equals(user.getRole()));
        }
        return "register";
    }

    @GetMapping("/products")
    @PreAuthorize("hasRole('OWNER')")
    public String products(Model model) {
        User user = getCurrentUser();
        if (user != null) {
            model.addAttribute("currentUser", user.getName());
            model.addAttribute("isOwner", true);
        }
        return "products";
    }

    @GetMapping("/checkout")
    public String checkout(Model model) {
        User user = getCurrentUser();
        if (user != null) {
            model.addAttribute("currentUser", user.getName());
            model.addAttribute("isOwner", "owner".equals(user.getRole()));
        }
        return "checkout";
    }

    @GetMapping("/reports")
    @PreAuthorize("hasRole('OWNER')")
    public String reports(Model model) {
        User user = getCurrentUser();
        if (user != null) {
            model.addAttribute("currentUser", user.getName());
        }
        return "redirect:/reports/daily";
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof User user) {
            return user;
        }
        return null;
    }
}
