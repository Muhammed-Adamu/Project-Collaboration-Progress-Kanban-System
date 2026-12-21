package com.kanban.controller;

import com.kanban.dto.AddMemberRequest;
import com.kanban.dto.ProjectMemberResponse;
import com.kanban.dto.ProjectRequest;
import com.kanban.dto.ProjectResponse;
import com.kanban.dto.RoleUpdateRequest;
import com.kanban.entity.User;
import com.kanban.repository.UserRepository;
import com.kanban.service.ProjectService;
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
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final UserRepository userRepository;

    public ProjectController(ProjectService projectService, UserRepository userRepository) {
        this.projectService = projectService;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.create(currentUserId(authentication), request));
    }

    @GetMapping
    public List<ProjectResponse> list(Authentication authentication) {
        return projectService.listForUser(currentUserId(authentication));
    }

    @GetMapping("/trash")
    public List<ProjectResponse> trash(Authentication authentication) {
        return projectService.listTrash(currentUserId(authentication));
    }

    @GetMapping("/{projectId}")
    public ProjectResponse get(@PathVariable Long projectId, Authentication authentication) {
        return projectService.get(projectId, currentUserId(authentication));
    }

    @PutMapping("/{projectId}")
    public ProjectResponse update(@PathVariable Long projectId,
                                  @Valid @RequestBody ProjectRequest request,
                                  Authentication authentication) {
        return projectService.update(projectId, currentUserId(authentication), request);
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> softDelete(@PathVariable Long projectId, Authentication authentication) {
        projectService.softDelete(projectId, currentUserId(authentication));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{projectId}/restore")
    public ResponseEntity<Void> restore(@PathVariable Long projectId, Authentication authentication) {
        projectService.restore(projectId, currentUserId(authentication));
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{projectId}/permanent")
    public ResponseEntity<Void> permanentDelete(@PathVariable Long projectId, Authentication authentication) {
        projectService.permanentDelete(projectId, currentUserId(authentication));
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/members")
    public List<ProjectMemberResponse> members(@PathVariable Long projectId, Authentication authentication) {
        return projectService.members(projectId, currentUserId(authentication));
    }

    @PostMapping("/{projectId}/members")
    public ResponseEntity<ProjectMemberResponse> addMember(@PathVariable Long projectId,
                                                           @Valid @RequestBody AddMemberRequest request,
                                                           Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(projectService.addMember(projectId, currentUserId(authentication), request));
    }

    @PutMapping("/{projectId}/members/{userId}")
    public ProjectMemberResponse updateRole(@PathVariable Long projectId,
                                            @PathVariable Long userId,
                                            @Valid @RequestBody RoleUpdateRequest request,
                                            Authentication authentication) {
        return projectService.updateRole(projectId, currentUserId(authentication), userId, request.role());
    }

    @DeleteMapping("/{projectId}/members/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long projectId,
                                             @PathVariable Long userId,
                                             Authentication authentication) {
        projectService.removeMember(projectId, currentUserId(authentication), userId);
        return ResponseEntity.noContent().build();
    }

    private Long currentUserId(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        return user.getId();
    }
}
