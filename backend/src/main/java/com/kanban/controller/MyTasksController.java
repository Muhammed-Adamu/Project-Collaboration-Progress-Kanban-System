package com.kanban.controller;

import com.kanban.dto.MyTaskResponse;
import com.kanban.entity.User;
import com.kanban.repository.UserRepository;
import com.kanban.service.TaskService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class MyTasksController {

    private final TaskService taskService;
    private final UserRepository userRepository;

    public MyTasksController(TaskService taskService, UserRepository userRepository) {
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public List<MyTaskResponse> myTasks(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        return taskService.myTasks(user.getId());
    }
}
