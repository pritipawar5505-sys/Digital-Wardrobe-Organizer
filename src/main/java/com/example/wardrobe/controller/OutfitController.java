package com.example.wardrobe.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.wardrobe.entity.Clothing;
import com.example.wardrobe.repository.ClothingRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class OutfitController {

    private final ClothingRepository clothingRepository;

    public OutfitController(
            ClothingRepository clothingRepository) {

        this.clothingRepository = clothingRepository;
    }

    // Open Outfit Suggestion Page
    @GetMapping("/suggestion")
    public String suggestion(HttpSession session) {

        if (session.getAttribute("userEmail") == null) {
            return "redirect:/";
        }

        return "suggestion";
    }

    // Find User's Clothes by Occasion
    @GetMapping("/suggest-outfit")
    public String suggestOutfit(
            @RequestParam("occasion") String occasion,
            Model model,
            HttpSession session) {

        if (session.getAttribute("userEmail") == null) {
            return "redirect:/";
        }

        String email = (String) session.getAttribute("userEmail");

        List<Clothing> matchingClothes =
                clothingRepository.findByOwnerEmail(email)
                    .stream()
                    .filter(item ->
                        occasion.equalsIgnoreCase(
                                item.getOccasion()))
                    .collect(Collectors.toList());

        model.addAttribute("suggestions", matchingClothes);

        model.addAttribute("selectedOccasion", occasion);

        return "suggestion";
    }
}