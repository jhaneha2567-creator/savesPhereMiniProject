package com.neha.savesphere.controller;

import com.neha.savesphere.dto.DashboardDto;
import com.neha.savesphere.model.User;
import com.neha.savesphere.service.DashboardService;
import com.neha.savesphere.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserService userService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getCurrentUser(userDetails.getUsername());
        DashboardDto dashboard = dashboardService.buildDashboard(user);
        model.addAttribute("dashboard", dashboard);
        model.addAttribute("user", user);
        return "dashboard";
    }
}
