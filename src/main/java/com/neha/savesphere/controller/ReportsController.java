package com.neha.savesphere.controller;

import com.neha.savesphere.model.User;
import com.neha.savesphere.service.ExportService;
import com.neha.savesphere.service.TransactionService;
import com.neha.savesphere.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportsController {

    private final UserService userService;
    private final ExportService exportService;
    private final TransactionService transactionService;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @GetMapping
    public String reports(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        LocalDate now = LocalDate.now();
        model.addAttribute("user", user);
        model.addAttribute("defaultStart", now.withDayOfMonth(1).format(FMT));
        model.addAttribute("defaultEnd", now.format(FMT));
        // Build yearly trend DTOs
        List<com.neha.savesphere.dto.YearlyTrendDto> yearlyTrends = transactionService.getYearlyTotals(user).stream()
                .map(row -> com.neha.savesphere.dto.YearlyTrendDto.builder()
                        .year(((Number) row[0]).intValue())
                        .income((java.math.BigDecimal) row[1])
                        .expense((java.math.BigDecimal) row[2])
                        .savings(((java.math.BigDecimal) row[1]).subtract((java.math.BigDecimal) row[2]))
                        .build())
                .collect(java.util.stream.Collectors.toList());
        model.addAttribute("yearlyTrends", yearlyTrends);
        return "reports";
    }

    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportCsv(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate start,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate end) throws Exception {
        User user = userService.getCurrentUser(userDetails.getUsername());
        byte[] data = exportService.exportCsv(user, start, end);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(data);
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportPdf(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate start,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate end) throws Exception {
        User user = userService.getCurrentUser(userDetails.getUsername());
        byte[] data = exportService.exportPdf(user, start, end);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=transactions.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(data);
    }
}
