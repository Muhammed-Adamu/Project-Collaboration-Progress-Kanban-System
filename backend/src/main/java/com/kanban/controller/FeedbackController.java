package com.kanban.controller;

import com.kanban.dto.FeedbackRequest;
import com.kanban.dto.FeedbackResponse;
import com.kanban.entity.User;
import com.kanban.repository.UserRepository;
import com.kanban.service.FeedbackService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final UserRepository userRepository;

    public FeedbackController(FeedbackService feedbackService, UserRepository userRepository) {
        this.feedbackService = feedbackService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<FeedbackResponse> list(@PathVariable Long projectId, Authentication authentication) {
        return feedbackService.list(projectId, currentUserId(authentication));
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> add(@PathVariable Long projectId,
                                                @Valid @RequestBody FeedbackRequest request,
                                                Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.add(projectId, currentUserId(authentication), request));
    }

    @DeleteMapping("/{feedbackId}")
    public ResponseEntity<Void> delete(@PathVariable Long projectId,
                                       @PathVariable Long feedbackId,
                                       Authentication authentication) {
        feedbackService.delete(projectId, feedbackId, currentUserId(authentication));
        return ResponseEntity.noContent().build();
    }

    private Long currentUserId(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        return user.getId();
    }
}
