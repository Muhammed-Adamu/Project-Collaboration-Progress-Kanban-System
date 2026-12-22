package com.kanban.controller;

import com.kanban.dto.ProjectStatsResponse;
import com.kanban.entity.User;
import com.kanban.repository.UserRepository;
import com.kanban.service.TaskService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects/{projectId}/stats")
public class StatsController {

    private final TaskService taskService;
    private final UserRepository userRepository;

    public StatsController(TaskService taskService, UserRepository userRepository) {
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ProjectStatsResponse stats(@PathVariable Long projectId, Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        return taskService.stats(projectId, user.getId());
    }
}
