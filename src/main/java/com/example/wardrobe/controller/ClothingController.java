package com.example.wardrobe.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.example.wardrobe.entity.Clothing;
import com.example.wardrobe.repository.ClothingRepository;

import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;

@Controller
public class ClothingController {

    private final ClothingRepository clothingRepository;

    public ClothingController(
            ClothingRepository clothingRepository) {

        this.clothingRepository = clothingRepository;
    }

    // Check Login Session
    private boolean isLoggedIn(HttpSession session) {

        return session.getAttribute("userEmail") != null;
    }

    // Open Add Clothes Page
    @GetMapping("/add-clothes")
    public String addClothes(Model model,
                             HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/";
        }

        model.addAttribute("clothing", new Clothing());

        return "add-clothes";
    }

    // Save Clothes
    @PostMapping("/save-clothes")
    public String saveClothes(

            @ModelAttribute("clothing") Clothing clothing,

            @RequestParam(value = "imageFile",
                    required = false) MultipartFile imageFile,

            HttpSession session) throws IOException {

        if (!isLoggedIn(session)) {
            return "redirect:/";
        }

        String email = (String) session.getAttribute("userEmail");

        clothing.setId(null);
        clothing.setOwnerEmail(email);

        if (imageFile != null && !imageFile.isEmpty()) {

            clothing.setImage(saveImage(imageFile));
        }

        normalizeLocation(clothing);

        clothingRepository.save(clothing);

        return "redirect:/dashboard";
    }

    // Image Upload Method
    private String saveImage(MultipartFile imageFile)
            throws IOException {

        Path uploadDir = Paths.get("uploads")
                .toAbsolutePath().normalize();

        Files.createDirectories(uploadDir);

        String originalName = imageFile.getOriginalFilename();

        if (originalName == null || originalName.isBlank()) {
            originalName = "image.jpg";
        }

        String fileName = UUID.randomUUID() + "_" +
                Paths.get(originalName).getFileName().toString();

        try (var input = imageFile.getInputStream()) {

            Files.copy(input, uploadDir.resolve(fileName));
        }

        return fileName;
    }

    // View Logged-in User's Clothes
    @GetMapping("/collection")
    public String viewCollection(Model model,
                                 HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/";
        }

        String email = (String) session.getAttribute("userEmail");

        model.addAttribute("clothes",
                clothingRepository.findByOwnerEmail(email));

        return "collection";
    }

    // Smart Wardrobe Rack
    @GetMapping("/wardrobe-rack")
    public String wardrobeRack(Model model,
                               HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/";
        }

        String email = (String) session.getAttribute("userEmail");

        List<Clothing> clothes =
                clothingRepository.findByOwnerEmail(email);

        Map<String, List<Clothing>> racks =
                new LinkedHashMap<>();

        for (int i = 1; i <= 5; i++) {

            racks.put("Rack " + i, new ArrayList<>());
        }

        Map<String, Integer> sectionCounts =
                new LinkedHashMap<>();

        for (char section = 'A'; section <= 'D'; section++) {

            sectionCounts.put("Section " + section, 0);
        }

        for (Clothing item : clothes) {

            normalizeLocation(item);

            String rack = item.getRackNumber();
            String section = item.getSectionName();

            if (rack != null && racks.containsKey(rack)) {

                racks.get(rack).add(item);
            }

            if (section != null &&
                    sectionCounts.containsKey(section)) {

                sectionCounts.put(section,
                        sectionCounts.get(section) + 1);
            }
        }

        model.addAttribute("clothes", clothes);
        model.addAttribute("racks", racks);
        model.addAttribute("sectionCounts", sectionCounts);
        model.addAttribute("totalClothes", clothes.size());

        return "wardrobe-rack";
    }

    // Delete User's Clothes
    @GetMapping("/delete-clothes/{id}")
    public String deleteClothes(@PathVariable Long id,
                                 HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/";
        }

        String email = (String) session.getAttribute("userEmail");

        clothingRepository.findByIdAndOwnerEmail(id, email)
                .ifPresent(clothingRepository::delete);

        return "redirect:/collection";
    }

    // Open Edit Clothes Page
    @GetMapping("/edit-clothes/{id}")
    public String editClothes(@PathVariable Long id,
                              Model model,
                              HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/";
        }

        String email = (String) session.getAttribute("userEmail");

        Clothing clothing = clothingRepository
                .findByIdAndOwnerEmail(id, email)
                .orElse(null);

        if (clothing == null) {
            return "redirect:/collection";
        }

        normalizeLocation(clothing);

        model.addAttribute("clothing", clothing);

        return "edit-clothes";
    }

    // Update Clothes
    @PostMapping("/update-clothes")
    public String updateClothes(

            @ModelAttribute("clothing") Clothing clothing,

            @RequestParam(value = "imageFile",
                    required = false) MultipartFile imageFile,

            HttpSession session) throws IOException {

        if (!isLoggedIn(session)) {
            return "redirect:/";
        }

        String email = (String) session.getAttribute("userEmail");

        Clothing existing = clothingRepository
                .findByIdAndOwnerEmail(clothing.getId(), email)
                .orElse(null);

        if (existing == null) {
            return "redirect:/collection";
        }

        existing.setName(clothing.getName());
        existing.setCategory(clothing.getCategory());
        existing.setColor(clothing.getColor());
        existing.setSeason(clothing.getSeason());
        existing.setOccasion(clothing.getOccasion());

        existing.setRackNumber(clothing.getRackNumber());
        existing.setSectionName(clothing.getSectionName());

        if (imageFile != null && !imageFile.isEmpty()) {

            existing.setImage(saveImage(imageFile));
        }

        normalizeLocation(existing);

        clothingRepository.save(existing);

        return "redirect:/collection";
    }

    // NEW: View Clothes According to Category
    @GetMapping("/category/{category}")
    public String viewCategory(

            @PathVariable("category") String category,
            Model model,
            HttpSession session) {

        if (!isLoggedIn(session)) {
            return "redirect:/";
        }

        String email = (String) session.getAttribute("userEmail");

        List<Clothing> clothes = clothingRepository
                .findByOwnerEmail(email)
                .stream()
                .filter(item -> item.getCategory() != null
                    && item.getCategory().trim()
                        .equalsIgnoreCase(category.trim()))
                .toList();

        model.addAttribute("clothes", clothes);
        model.addAttribute("category", category);
        model.addAttribute("totalClothes", clothes.size());

        return "category-clothes";
    }

    // Normalize Rack and Section Format
    private void normalizeLocation(Clothing clothing) {

        String rack = clothing.getRackNumber();
        String section = clothing.getSectionName();

        // Format Rack Number
        if (rack != null) {

            rack = rack.trim();

            for (int i = 1; i <= 5; i++) {

                if (rack.equals("0" + i) ||
                    rack.equals(String.valueOf(i)) ||
                    rack.equalsIgnoreCase("Rack " + i)) {

                    rack = "Rack " + i;
                    break;
                }
            }

            clothing.setRackNumber(rack);
        }

        // Format Section Name
        if (section != null) {

            section = section.trim();

            for (char s = 'A'; s <= 'D'; s++) {

                if (section.equalsIgnoreCase(String.valueOf(s)) ||
                    section.equalsIgnoreCase("Section " + s)) {

                    section = "Section " + s;
                    break;
                }
            }

            clothing.setSectionName(section);
        }
    }
}