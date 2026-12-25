package com.kanban.controller;

import com.kanban.dto.StatusUpdateRequest;
import com.kanban.dto.AssigneeUpdateRequest;
import com.kanban.dto.TaskActivityResponse;
import com.kanban.dto.TaskRequest;
import com.kanban.dto.TaskResponse;
import com.kanban.entity.User;
import com.kanban.repository.UserRepository;
import com.kanban.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {

    private final TaskService taskService;
    private final UserRepository userRepository;

    public TaskController(TaskService taskService, UserRepository userRepository) {
        this.taskService = taskService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<TaskResponse> create(@PathVariable Long projectId,
                                               @Valid @RequestBody TaskRequest request,
                                               Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskService.create(projectId, currentUserId(authentication), request));
    }

    @GetMapping
    public List<TaskResponse> list(@PathVariable Long projectId, Authentication authentication) {
        return taskService.list(projectId, currentUserId(authentication));
    }

    @PutMapping("/{taskId}/status")
    public TaskResponse updateStatus(@PathVariable Long projectId,
                                     @PathVariable Long taskId,
                                     @Valid @RequestBody StatusUpdateRequest request,
                                     Authentication authentication) {
        return taskService.updateStatus(projectId, taskId, currentUserId(authentication), request);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> delete(@PathVariable Long projectId,
                                       @PathVariable Long taskId,
                                       Authentication authentication) {
        taskService.delete(projectId, taskId, currentUserId(authentication));
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{taskId}/assignee")
    public TaskResponse reassign(@PathVariable Long projectId,
                                 @PathVariable Long taskId,
                                 @Valid @RequestBody AssigneeUpdateRequest request,
                                 Authentication authentication) {
        return taskService.reassign(projectId, taskId, currentUserId(authentication), request.assigneeId());
    }

    @GetMapping("/{taskId}/activities")
    public List<TaskActivityResponse> activities(@PathVariable Long projectId,
                                                 @PathVariable Long taskId,
                                                 Authentication authentication) {
        return taskService.activities(projectId, taskId, currentUserId(authentication));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        return user.getId();
    }
}
