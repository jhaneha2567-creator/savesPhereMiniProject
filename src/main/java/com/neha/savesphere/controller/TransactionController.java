package com.neha.savesphere.controller;

import com.neha.savesphere.dto.TransactionDto;
import com.neha.savesphere.model.Category;
import com.neha.savesphere.model.Transaction;
import com.neha.savesphere.model.TransactionType;
import com.neha.savesphere.model.User;
import com.neha.savesphere.service.TagService;
import com.neha.savesphere.service.TransactionService;
import com.neha.savesphere.service.UserService;
import com.opencsv.CSVReader;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

@Controller
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final UserService userService;
    private final TagService tagService;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails userDetails,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(required = false) TransactionType type,
                       @RequestParam(required = false) Category category,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                       @RequestParam(required = false) String q,
                       Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());

        Page<Transaction> transactions;
        if (q != null && !q.isBlank()) {
            transactions = transactionService.searchTransactions(user, q.trim(), page, 10);
        } else {
            if (start == null) start = LocalDate.now().minusYears(10);
            if (end == null) end = LocalDate.now().plusDays(1);
            transactions = transactionService.filterTransactions(user, type, category, start, end, page, 10);
        }

        model.addAttribute("transactions", transactions);
        model.addAttribute("types", TransactionType.values());
        model.addAttribute("categories", Category.values());
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("startDate", start);
        model.addAttribute("endDate", end);
        model.addAttribute("searchQuery", q);
        model.addAttribute("user", user);
        model.addAttribute("tags", tagService.getTags(user));
        return "transactions/list";
    }

    @GetMapping("/new")
    public String newForm(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        TransactionDto dto = new TransactionDto();
        dto.setTransactionDate(LocalDate.now());
        model.addAttribute("transactionDto", dto);
        model.addAttribute("categories", Category.values());
        model.addAttribute("types", TransactionType.values());
        model.addAttribute("user", user);
        model.addAttribute("tags", tagService.getTags(user));
        return "transactions/form";
    }

    @PostMapping("/new")
    public String create(@AuthenticationPrincipal UserDetails userDetails,
                         @Valid @ModelAttribute TransactionDto transactionDto,
                         BindingResult result, Model model,
                         RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        if (result.hasErrors()) {
            model.addAttribute("categories", Category.values());
            model.addAttribute("types", TransactionType.values());
            model.addAttribute("user", user);
            model.addAttribute("tags", tagService.getTags(user));
            return "transactions/form";
        }
        transactionService.save(transactionDto, user);
        redirectAttributes.addFlashAttribute("success", "Transaction added successfully!");
        return "redirect:/transactions";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@AuthenticationPrincipal UserDetails userDetails,
                           @PathVariable Long id, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        Transaction transaction = transactionService.findByIdAndUser(id, user);
        model.addAttribute("transactionDto", transactionService.toDto(transaction));
        model.addAttribute("categories", Category.values());
        model.addAttribute("types", TransactionType.values());
        model.addAttribute("user", user);
        model.addAttribute("editMode", true);
        model.addAttribute("tags", tagService.getTags(user));
        return "transactions/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@AuthenticationPrincipal UserDetails userDetails,
                         @PathVariable Long id,
                         @Valid @ModelAttribute TransactionDto transactionDto,
                         BindingResult result, Model model,
                         RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        if (result.hasErrors()) {
            model.addAttribute("categories", Category.values());
            model.addAttribute("types", TransactionType.values());
            model.addAttribute("user", user);
            model.addAttribute("editMode", true);
            model.addAttribute("tags", tagService.getTags(user));
            return "transactions/form";
        }
        transactionService.update(id, transactionDto, user);
        redirectAttributes.addFlashAttribute("success", "Transaction updated successfully!");
        return "redirect:/transactions";
    }

    @PostMapping("/{id}/delete")
    public String delete(@AuthenticationPrincipal UserDetails userDetails,
                         @PathVariable Long id, RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        transactionService.delete(id, user);
        redirectAttributes.addFlashAttribute("success", "Transaction deleted.");
        return "redirect:/transactions";
    }

    @PostMapping("/import")
    public String importCsv(@AuthenticationPrincipal UserDetails userDetails,
                            @RequestParam("file") MultipartFile file,
                            RedirectAttributes redirectAttributes) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        int count = 0;
        try (CSVReader reader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
            String[] line;
            boolean first = true;
            while ((line = reader.readNext()) != null) {
                if (first) { first = false; continue; } // skip header
                if (line.length < 6) continue;
                try {
                    final String[] row = line;
                    LocalDate date = LocalDate.parse(row[0].trim(), DATE_FMT);
                    String title = row[1].trim();
                    String desc = row[2].trim();
                    TransactionType type = TransactionType.valueOf(row[3].trim().toUpperCase());
                    Category cat = Arrays.stream(Category.values())
                            .filter(c -> c.getDisplayName().equalsIgnoreCase(row[4].trim()) || c.name().equalsIgnoreCase(row[4].trim()))
                            .findFirst().orElse(Category.OTHER_EXPENSE);
                    BigDecimal amount = new BigDecimal(row[5].trim());
                    TransactionDto dto = TransactionDto.builder()
                            .title(title).description(desc).amount(amount)
                            .type(type).category(cat).transactionDate(date).build();
                    transactionService.save(dto, user);
                    count++;
                } catch (Exception ignored) {}
            }
            redirectAttributes.addFlashAttribute("success", count + " transactions imported successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Import failed: " + e.getMessage());
        }
        return "redirect:/transactions";
    }
}
