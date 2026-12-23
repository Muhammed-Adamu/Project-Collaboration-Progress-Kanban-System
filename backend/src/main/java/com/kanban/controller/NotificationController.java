package com.kanban.controller;

import com.kanban.dto.NotificationResponse;
import com.kanban.entity.User;
import com.kanban.repository.UserRepository;
import com.kanban.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(NotificationService notificationService, UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public List<NotificationResponse> list(Authentication authentication) {
        return notificationService.list(currentUserId(authentication));
    }

    @GetMapping("/unread-count")
    public long unreadCount(Authentication authentication) {
        return notificationService.unreadCount(currentUserId(authentication));
    }

    @PostMapping("/{notificationId}/read")
    public void markRead(@PathVariable Long notificationId, Authentication authentication) {
        notificationService.markRead(notificationId, currentUserId(authentication));
    }

    @PostMapping("/read-all")
    public void markAllRead(Authentication authentication) {
        notificationService.markAllRead(currentUserId(authentication));
    }

    private Long currentUserId(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        return user.getId();
    }
}
