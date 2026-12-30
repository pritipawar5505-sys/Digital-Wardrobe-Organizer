package com.example.wardrobe.controller;

import java.util.List;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.example.wardrobe.entity.User;
import com.example.wardrobe.entity.Clothing;
import com.example.wardrobe.entity.Role;

import com.example.wardrobe.repository.UserRepository;
import com.example.wardrobe.repository.ClothingRepository;

@Controller
public class HomeController {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;
    private final ClothingRepository clothingRepository;

    public HomeController(UserRepository userRepository,
                          BCryptPasswordEncoder encoder,
                          ClothingRepository clothingRepository) {

        this.userRepository = userRepository;
        this.encoder = encoder;
        this.clothingRepository = clothingRepository;
    }

    @GetMapping("/")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(
            @RequestParam String email,
            @RequestParam String password,
            Model model,
            HttpSession session) {

        User user = userRepository.findByEmail(
                email.trim().toLowerCase()).orElse(null);

        if (user != null &&
                encoder.matches(password, user.getPassword())) {

            session.setAttribute("userName", user.getName());
            session.setAttribute("userEmail", user.getEmail());

            session.setAttribute("userRole",
                    user.getRole() == null
                            ? Role.USER.name()
                            : user.getRole().name());

            if (user.getRole() == Role.ADMIN) {
                return "redirect:/admin/dashboard";
            }

            return "redirect:/dashboard";
        }

        model.addAttribute("error", "Invalid email or password");
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @PostMapping("/register")
    public String saveUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            Model model) {

        email = email.trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            model.addAttribute("error", "Email already registered");
            return "register";
        }

        User user = new User();

        user.setName(name.trim());
        user.setEmail(email);
        user.setPassword(encoder.encode(password));
        user.setRole(Role.USER);

        userRepository.save(user);

        return "redirect:/";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpSession session) {

        String email = (String) session.getAttribute("userEmail");
        String name = (String) session.getAttribute("userName");

        if (email == null) {
            return "redirect:/";
        }

        List<Clothing> clothes =
                clothingRepository.findByOwnerEmail(email);

        long totalClothes = clothes.size();

        long totalCategories = clothes.stream()
                .map(Clothing::getCategory)
                .filter(value -> value != null && !value.isBlank())
                .distinct().count();

        long totalColors = clothes.stream()
                .map(Clothing::getColor)
                .filter(value -> value != null && !value.isBlank())
                .distinct().count();

        long totalOccasions = clothes.stream()
                .map(Clothing::getOccasion)
                .filter(value -> value != null && !value.isBlank())
                .distinct().count();

        model.addAttribute("userName", name);
        model.addAttribute("userEmail", email);
        model.addAttribute("totalClothes", totalClothes);
        model.addAttribute("totalCategories", totalCategories);
        model.addAttribute("totalColors", totalColors);
        model.addAttribute("totalOccasions", totalOccasions);

        return "index";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {

        session.invalidate();
        return "redirect:/";
    }
}