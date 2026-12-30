package com.example.wardrobe.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.wardrobe.repository.UserRepository;
import com.example.wardrobe.repository.ClothingRepository;

@Controller
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ClothingRepository clothingRepository;

    @GetMapping("/admin/dashboard")
    public String adminDashboard(HttpSession session, Model model) {

        if (session.getAttribute("userEmail") == null) {
            return "redirect:/";
        }

        if (!"ADMIN".equals(session.getAttribute("userRole"))) {
            return "redirect:/dashboard";
        }

        model.addAttribute("adminName",
                session.getAttribute("userName"));

        model.addAttribute("totalUsers",
                userRepository.count());

        model.addAttribute("totalClothes",
                clothingRepository.count());

        return "admin-dashboard";
    }

    @GetMapping("/admin/users")
    public String viewUsers(HttpSession session, Model model) {

        if (session.getAttribute("userEmail") == null) {
            return "redirect:/";
        }

        if (!"ADMIN".equals(session.getAttribute("userRole"))) {
            return "redirect:/dashboard";
        }

        model.addAttribute("users", userRepository.findAll());

        return "admin-users";
    }
}