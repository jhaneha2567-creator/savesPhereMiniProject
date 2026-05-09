package com.neha.savesphere.controller;

import com.neha.savesphere.dto.BudgetDto;
import com.neha.savesphere.dto.BudgetStatusDto;
import com.neha.savesphere.model.Budget;
import com.neha.savesphere.model.Category;
import com.neha.savesphere.model.User;
import com.neha.savesphere.service.BudgetService;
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
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;
    private final UserService userService;

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails,
                       @RequestParam(required = false) Integer month,
                       @RequestParam(required = false) Integer year,
                       Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        LocalDate now = LocalDate.now();
        if (month == null) month = now.getMonthValue();
        if (year == null) year = now.getYear();

        List<BudgetStatusDto> statuses = budgetService.getBudgetStatuses(user, month, year);
        model.addAttribute("budgetStatuses", statuses);
        model.addAttribute("selectedMonth", month);
        model.addAttribute("selectedYear", year);
        model.addAttribute("user", user);
        return "budgets/list";
    }

    @GetMapping("/new")
    public String newForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        LocalDate now = LocalDate.now();
        BudgetDto dto = new BudgetDto();
        dto.setBudgetMonth(now.getMonthValue());
        dto.setBudgetYear(now.getYear());
        // Only expense categories
        List<Category> expenseCategories = Arrays.stream(Category.values())
                .filter(Category::isExpense).collect(Collectors.toList());
        model.addAttribute("budgetDto", dto);
        model.addAttribute("categories", expenseCategories);
        model.addAttribute("user", user);
        return "budgets/form";
    }

    @PostMapping("/new")
    public String create(@AuthenticationPrincipal UserDetails userDetails,
                         @Valid @ModelAttribute BudgetDto budgetDto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        if (result.hasErrors()) {
            List<Category> expenseCategories = Arrays.stream(Category.values())
                    .filter(Category::isExpense).collect(Collectors.toList());
            model.addAttribute("categories", expenseCategories);
            model.addAttribute("user", user);
            return "budgets/form";
        }
        budgetService.save(budgetDto, user);
        redirectAttributes.addFlashAttribute("success", "Budget saved successfully!");
        return "redirect:/budgets";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@AuthenticationPrincipal UserDetails userDetails,
                           @PathVariable Long id, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        Budget budget = budgetService.findByIdAndUser(id, user);
        List<Category> expenseCategories = Arrays.stream(Category.values())
                .filter(Category::isExpense).collect(Collectors.toList());
        model.addAttribute("budgetDto", budgetService.toDto(budget));
        model.addAttribute("categories", expenseCategories);
        model.addAttribute("user", user);
        model.addAttribute("editMode", true);
        return "budgets/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@AuthenticationPrincipal UserDetails userDetails,
                         @PathVariable Long id,
                         @Valid @ModelAttribute BudgetDto budgetDto,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        if (result.hasErrors()) {
            List<Category> expenseCategories = Arrays.stream(Category.values())
                    .filter(Category::isExpense).collect(Collectors.toList());
            model.addAttribute("categories", expenseCategories);
            model.addAttribute("user", user);
            model.addAttribute("editMode", true);
            return "budgets/form";
        }
        budgetDto.setId(id);
        budgetService.save(budgetDto, user);
        redirectAttributes.addFlashAttribute("success", "Budget updated successfully!");
        return "redirect:/budgets";
    }

    @PostMapping("/{id}/delete")
    public String delete(@AuthenticationPrincipal UserDetails userDetails,
                         @PathVariable Long id,
                         RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        budgetService.delete(id, user);
        redirectAttributes.addFlashAttribute("success", "Budget deleted.");
        return "redirect:/budgets";
    }
}
