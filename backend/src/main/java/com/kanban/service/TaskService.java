package com.kanban.service;

import com.kanban.dto.StatusUpdateRequest;
import com.kanban.dto.TaskRequest;
import com.kanban.dto.TaskResponse;
import com.kanban.entity.ProjectMember;
import com.kanban.entity.ProjectRole;
import com.kanban.entity.Task;
import com.kanban.entity.TaskStatus;
import com.kanban.entity.User;
import com.kanban.exception.ForbiddenException;
import com.kanban.exception.ProjectNotFoundException;
import com.kanban.repository.ProjectMemberRepository;
import com.kanban.repository.TaskRepository;
import com.kanban.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository,
                       ProjectMemberRepository memberRepository,
                       UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TaskResponse create(Long projectId, Long creatorId, TaskRequest request) {
        requireLeader(projectId, creatorId);
        if (!memberRepository.existsByProjectIdAndUserId(projectId, request.assigneeId())) {
            throw new IllegalArgumentException("Assignee is not a member of this project");
        }
        Task task = new Task();
        task.setProjectId(projectId);
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setAssigneeId(request.assigneeId());
        task.setCreatorId(creatorId);
        task.setStartDate(request.startDate());
        task.setDueDate(request.dueDate());
        task.setStatus(TaskStatus.TODO);
        taskRepository.save(task);
        return toResponse(task);
    }

    public List<TaskResponse> list(Long projectId, Long userId) {
        requireMembership(projectId, userId);
        return taskRepository.findByProjectIdOrderByCreatedAtAsc(projectId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TaskResponse updateStatus(Long projectId, Long taskId, Long userId, StatusUpdateRequest request) {
        requireMembership(projectId, userId);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ProjectNotFoundException("Task not found"));
        boolean leader = isLeader(projectId, userId);
        boolean assignee = task.getAssigneeId().equals(userId);
        if (!leader && !assignee) {
            throw new ForbiddenException("Only the assignee or team leader can update this task");
        }
        task.setStatus(request.status());
        if (request.status() == TaskStatus.COMPLETED) {
            task.setCompletedAt(LocalDateTime.now());
        } else {
            task.setCompletedAt(null);
        }
        task.setUpdatedAt(Instant.now());
        taskRepository.save(task);
        return toResponse(task);
    }

    @Transactional
    public void delete(Long projectId, Long taskId, Long userId) {
        requireLeader(projectId, userId);
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ProjectNotFoundException("Task not found"));
        taskRepository.delete(task);
    }

    private boolean isLeader(Long projectId, Long userId) {
        return memberRepository.findByProjectIdAndUserId(projectId, userId)
                .map(ProjectMember::getRole)
                .filter(role -> role == ProjectRole.LEADER)
                .isPresent();
    }

    private void requireLeader(Long projectId, Long userId) {
        if (!isLeader(projectId, userId)) {
            throw new ForbiddenException("Only the team leader can perform this action");
        }
    }

    private void requireMembership(Long projectId, Long userId) {
        if (!memberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new ForbiddenException("You are not a member of this project");
        }
    }

    private TaskResponse toResponse(Task task) {
        String assigneeName = userRepository.findById(task.getAssigneeId())
                .map(User::getRealName)
                .orElse("Unknown");
        boolean overdue = task.getStatus() != TaskStatus.COMPLETED
                && task.getDueDate() != null
                && task.getDueDate().isBefore(LocalDate.now());
        return new TaskResponse(
                task.getId(),
                task.getProjectId(),
                task.getTitle(),
                task.getDescription(),
                task.getAssigneeId(),
                assigneeName,
                task.getCreatorId(),
                task.getStatus(),
                task.getStartDate(),
                task.getDueDate(),
                task.getCompletedAt(),
                overdue,
                task.getCreatedAt()
        );
    }
}
