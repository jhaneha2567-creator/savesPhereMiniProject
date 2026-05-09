package com.neha.savesphere.controller;

import com.neha.savesphere.dto.RecurringTransactionDto;
import com.neha.savesphere.model.Category;
import com.neha.savesphere.model.RecurringTransaction;
import com.neha.savesphere.model.TransactionType;
import com.neha.savesphere.model.User;
import com.neha.savesphere.service.RecurringTransactionService;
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

@Controller
@RequestMapping("/recurring")
@RequiredArgsConstructor
public class RecurringController {

    private final RecurringTransactionService recurringService;
    private final UserService userService;

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        model.addAttribute("recurring", recurringService.getAll(user));
        model.addAttribute("user", user);
        return "recurring/list";
    }

    @GetMapping("/new")
    public String newForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        RecurringTransactionDto dto = new RecurringTransactionDto();
        dto.setStartDate(LocalDate.now());
        dto.setType(TransactionType.EXPENSE);
        model.addAttribute("recurringDto", dto);
        model.addAttribute("categories", Category.values());
        model.addAttribute("types", TransactionType.values());
        model.addAttribute("frequencies", RecurringTransaction.Frequency.values());
        model.addAttribute("user", user);
        return "recurring/form";
    }

    @PostMapping("/new")
    public String create(@AuthenticationPrincipal UserDetails userDetails,
                         @Valid @ModelAttribute RecurringTransactionDto recurringDto,
                         BindingResult result, Model model,
                         RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        if (result.hasErrors()) {
            model.addAttribute("categories", Category.values());
            model.addAttribute("types", TransactionType.values());
            model.addAttribute("frequencies", RecurringTransaction.Frequency.values());
            model.addAttribute("user", user);
            return "recurring/form";
        }
        recurringService.save(recurringDto, user);
        redirectAttributes.addFlashAttribute("success", "Recurring transaction saved!");
        return "redirect:/recurring";
    }

    @PostMapping("/{id}/delete")
    public String delete(@AuthenticationPrincipal UserDetails userDetails,
                         @PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        recurringService.delete(id, user);
        redirectAttributes.addFlashAttribute("success", "Recurring transaction deleted.");
        return "redirect:/recurring";
    }
}
