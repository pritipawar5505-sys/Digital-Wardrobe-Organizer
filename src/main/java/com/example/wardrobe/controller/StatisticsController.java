package com.example.wardrobe.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.wardrobe.entity.Clothing;
import com.example.wardrobe.repository.ClothingRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class StatisticsController {

    private final ClothingRepository clothingRepository;

    public StatisticsController(
            ClothingRepository clothingRepository) {
        this.clothingRepository = clothingRepository;
    }

    @GetMapping("/statistics")
    public String statistics(Model model, HttpSession session) {

        // Check login session
        String email = (String) session.getAttribute("userEmail");

        if (email == null) {
            return "redirect:/";
        }

        // Get only logged-in user's clothes
        List<Clothing> clothes =
                clothingRepository.findByOwnerEmail(email);

        long totalClothes = clothes.size();

        long totalCategories = clothes.stream()
                .map(Clothing::getCategory)
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .count();

        long totalColors = clothes.stream()
                .map(Clothing::getColor)
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .count();

        long totalOccasions = clothes.stream()
                .map(Clothing::getOccasion)
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .count();

        Map<String, Long> categoryCounts = clothes.stream()
                .filter(item -> item.getCategory() != null
                        && !item.getCategory().isBlank())
                .collect(Collectors.groupingBy(
                        Clothing::getCategory,
                        Collectors.counting()));

        model.addAttribute("totalClothes", totalClothes);
        model.addAttribute("totalCategories", totalCategories);
        model.addAttribute("totalColors", totalColors);
        model.addAttribute("totalOccasions", totalOccasions);
        model.addAttribute("categoryCounts", categoryCounts);

        return "statistics";
    }
}