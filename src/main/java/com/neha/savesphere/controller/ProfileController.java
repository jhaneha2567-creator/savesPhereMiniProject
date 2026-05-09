package com.neha.savesphere.controller;

import com.neha.savesphere.dto.ChangePasswordDto;
import com.neha.savesphere.dto.UserSettingsDto;
import com.neha.savesphere.model.User;
import com.neha.savesphere.model.UserSettings;
import com.neha.savesphere.service.UserService;
import com.neha.savesphere.service.UserSettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final UserSettingsService settingsService;

    @GetMapping
    public String profile(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        UserSettings settings = settingsService.getOrCreate(user);
        model.addAttribute("user", user);
        model.addAttribute("settings", settingsService.toDto(settings));
        model.addAttribute("changePasswordDto", new ChangePasswordDto());
        model.addAttribute("months", new String[]{"", "January","February","March","April","May","June",
                "July","August","September","October","November","December"});
        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(@AuthenticationPrincipal UserDetails userDetails,
                                @RequestParam String fullName,
                                @RequestParam String email,
                                RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        try {
            userService.updateProfile(user, fullName, email);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/password")
    public String changePassword(@AuthenticationPrincipal UserDetails userDetails,
                                 @Valid @ModelAttribute ChangePasswordDto dto,
                                 BindingResult result,
                                 RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Please fix validation errors.");
            return "redirect:/profile";
        }
        try {
            userService.changePassword(user, dto);
            redirectAttributes.addFlashAttribute("success", "Password changed successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/settings")
    public String saveSettings(@AuthenticationPrincipal UserDetails userDetails,
                               @ModelAttribute UserSettingsDto dto,
                               RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        settingsService.save(user, dto);
        redirectAttributes.addFlashAttribute("success", "Settings saved!");
        return "redirect:/profile";
    }
}
