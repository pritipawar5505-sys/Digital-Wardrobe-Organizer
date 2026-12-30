package com.example.wardrobe.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.wardrobe.repository.ClothingRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class CategoryController {

    private final ClothingRepository clothingRepository;

    public CategoryController(ClothingRepository clothingRepository) {
        this.clothingRepository = clothingRepository;
    }

    @GetMapping("/categories")
    public String categories(Model model, HttpSession session) {

        // Check login session
        if (session.getAttribute("userEmail") == null) {
            return "redirect:/";
        }

        String email = (String) session.getAttribute("userEmail");

        model.addAttribute("clothes",
                clothingRepository.findByOwnerEmail(email));

        return "categories";
    }
}