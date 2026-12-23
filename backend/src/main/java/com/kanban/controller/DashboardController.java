package com.kanban.controller;

import com.kanban.dto.DashboardSummary;
import com.kanban.entity.User;
import com.kanban.repository.UserRepository;
import com.kanban.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    public DashboardController(DashboardService dashboardService, UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.userRepository = userRepository;
    }

    @GetMapping("/summary")
    public DashboardSummary summary(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        return dashboardService.summary(user.getId());
    }
}
