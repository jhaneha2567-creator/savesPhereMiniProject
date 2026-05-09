package com.neha.savesphere.controller;

import com.neha.savesphere.dto.SavingsGoalDto;
import com.neha.savesphere.model.SavingsGoal;
import com.neha.savesphere.model.User;
import com.neha.savesphere.service.SavingsGoalService;
import com.neha.savesphere.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/goals")
@RequiredArgsConstructor
public class SavingsGoalController {

    private final SavingsGoalService goalService;
    private final UserService userService;

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        List<SavingsGoal> goals = goalService.getGoals(user);
        model.addAttribute("goals", goals);
        model.addAttribute("user", user);
        return "goals/list";
    }

    @GetMapping("/new")
    public String newForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        SavingsGoalDto dto = new SavingsGoalDto();
        dto.setTargetDate(LocalDate.now().plusMonths(6));
        model.addAttribute("goalDto", dto);
        model.addAttribute("user", user);
        return "goals/form";
    }

    @PostMapping("/new")
    public String create(@AuthenticationPrincipal UserDetails userDetails,
                         @Valid @ModelAttribute SavingsGoalDto goalDto,
                         BindingResult result, Model model,
                         RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        if (result.hasErrors()) { model.addAttribute("user", user); return "goals/form"; }
        goalService.save(goalDto, user);
        redirectAttributes.addFlashAttribute("success", "Goal created!");
        return "redirect:/goals";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@AuthenticationPrincipal UserDetails userDetails,
                           @PathVariable Long id, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        model.addAttribute("goalDto", goalService.toDto(goalService.findByIdAndUser(id, user)));
        model.addAttribute("user", user);
        model.addAttribute("editMode", true);
        return "goals/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@AuthenticationPrincipal UserDetails userDetails,
                         @PathVariable Long id,
                         @Valid @ModelAttribute SavingsGoalDto goalDto,
                         BindingResult result, Model model,
                         RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        if (result.hasErrors()) { model.addAttribute("user", user); model.addAttribute("editMode", true); return "goals/form"; }
        goalDto.setId(id);
        goalService.save(goalDto, user);
        redirectAttributes.addFlashAttribute("success", "Goal updated!");
        return "redirect:/goals";
    }

    @PostMapping("/{id}/delete")
    public String delete(@AuthenticationPrincipal UserDetails userDetails,
                         @PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        goalService.delete(id, user);
        redirectAttributes.addFlashAttribute("success", "Goal deleted.");
        return "redirect:/goals";
    }
}
