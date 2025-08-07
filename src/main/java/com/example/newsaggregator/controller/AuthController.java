package com.example.newsaggregator.controller;

import com.example.newsaggregator.dto.RegisterDto;
import com.example.newsaggregator.service.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@AllArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new RegisterDto());
        return "register";
    }

    @PostMapping("/register/save")
    public String registerUser(@Valid @ModelAttribute("user") RegisterDto registerDto,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("user", registerDto);
            return "register";
        }
        try {
            userService.registerUser(registerDto);
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please check your email for a verification link.");
            return "redirect:/login";
        } catch (RuntimeException e) {
            result.rejectValue("email", "error.user", e.getMessage());
            model.addAttribute("user", registerDto);
            return "register";
        }
    }
    
    @GetMapping("/auth/verify")
    public String verifyUser(@RequestParam("token") String token, Model model) {
        boolean verified = userService.verifyUser(token);
        if (verified) {
            model.addAttribute("message", "Your account has been successfully verified! You can now log in.");
        } else {
            model.addAttribute("message", "Invalid verification token. Please try registering again.");
        }
        return "message";
    }
}