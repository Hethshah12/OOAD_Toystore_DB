package com.pes.toystore.controller;

import com.pes.toystore.dto.RegisterDto;
import com.pes.toystore.model.User;
import com.pes.toystore.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * AuthController – handles all authentication-related HTTP requests.
 */
@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // ── Login ─────────────────────────────────────────────────────────────────

    @GetMapping("/login")
    public String showLoginPage(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            Model model) {

        if (error != null) {
            model.addAttribute("errorMsg", "Invalid email or password. Please try again.");
        }
        if (logout != null) {
            model.addAttribute("successMsg", "You have been logged out successfully.");
        }
        return "auth/login";
    }

    // ── Register ──────────────────────────────────────────────────────────────

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registerDto", new RegisterDto());
        return "auth/register";
    }

    @PostMapping("/register")
    public String processRegister(
            @Valid @ModelAttribute("registerDto") RegisterDto registerDto,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttrs) {

        // Validation errors from @Valid annotations
        if (result.hasErrors()) {
            return "auth/register";
        }

        // Business logic validation (email uniqueness, password match)
        try {
            User user = userService.registerUser(registerDto);

            // In a real app: send verification email here
            // For now, expose the token as a verification link for dev/demo
            redirectAttrs.addFlashAttribute("successMsg",
                "Account created! Please verify your email. " +
                "[Dev mode] Verify link: /auth/verify?token=" + user.getVerificationToken());
            return "redirect:/auth/login";

        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMsg", e.getMessage());
            return "auth/register";
        }
    }

    // ── Email Verification ────────────────────────────────────────────────────

    @GetMapping("/verify")
    public String verifyEmail(@RequestParam String token, RedirectAttributes redirectAttrs) {
        boolean verified = userService.verifyEmail(token);

        if (verified) {
            redirectAttrs.addFlashAttribute("successMsg",
                "✅ Email verified successfully! You can now log in.");
        } else {
            redirectAttrs.addFlashAttribute("errorMsg",
                "Invalid or expired verification link.");
        }
        return "redirect:/auth/login";
    }
}
