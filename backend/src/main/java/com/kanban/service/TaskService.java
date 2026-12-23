package com.kanban.service;

import com.kanban.dto.StatusUpdateRequest;
import com.kanban.dto.TaskRequest;
import com.kanban.dto.MemberWorkload;
import com.kanban.dto.MyTaskResponse;
import com.kanban.dto.ProjectStatsResponse;
import com.kanban.dto.TaskResponse;
import com.kanban.entity.Project;
import com.kanban.entity.ProjectMember;
import com.kanban.entity.ProjectRole;
import com.kanban.entity.Task;
import com.kanban.entity.TaskStatus;
import com.kanban.entity.User;
import com.kanban.exception.ForbiddenException;
import com.kanban.exception.ProjectNotFoundException;
import com.kanban.repository.ProjectMemberRepository;
import com.kanban.repository.ProjectRepository;
import com.kanban.repository.TaskRepository;
import com.kanban.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final NotificationService notificationService;

    public TaskService(TaskRepository taskRepository,
                       ProjectMemberRepository memberRepository,
                       UserRepository userRepository,
                       ProjectRepository projectRepository,
                       NotificationService notificationService) {
        this.taskRepository = taskRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.notificationService = notificationService;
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
        if (!task.getAssigneeId().equals(creatorId)) {
            notificationService.notify(task.getAssigneeId(), "You were assigned a task: " + task.getTitle(), projectId);
        }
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

    public List<MyTaskResponse> myTasks(Long userId) {
        return taskRepository.findByAssigneeIdOrderByDueDateAsc(userId).stream()
                .map(task -> {
                    String projectName = projectRepository.findById(task.getProjectId())
                            .map(Project::getName)
                            .orElse("Unknown");
                    boolean overdue = task.getStatus() != TaskStatus.COMPLETED
                            && task.getDueDate().isBefore(LocalDate.now());
                    return new MyTaskResponse(
                            task.getId(),
                            task.getProjectId(),
                            projectName,
                            task.getTitle(),
                            task.getStatus(),
                            task.getDueDate(),
                            overdue
                    );
                })
                .toList();
    }

    public ProjectStatsResponse stats(Long projectId, Long userId) {
        requireMembership(projectId, userId);
        List<Task> tasks = taskRepository.findByProjectIdOrderByCreatedAtAsc(projectId);
        long total = tasks.size();
        long completed = tasks.stream()
                .filter(task -> task.getStatus() == TaskStatus.COMPLETED)
                .count();
        double rate = total == 0 ? 0.0 : Math.round(completed * 1000.0 / total) / 10.0;

        Map<String, Long> counts = new LinkedHashMap<>();
        for (TaskStatus status : TaskStatus.values()) {
            counts.put(status.name(), 0L);
        }
        for (Task task : tasks) {
            counts.merge(task.getStatus().name(), 1L, Long::sum);
        }

        Map<Long, long[]> workloadMap = new LinkedHashMap<>();
        for (Task task : tasks) {
            long[] entry = workloadMap.computeIfAbsent(task.getAssigneeId(), key -> new long[2]);
            entry[0]++;
            if (task.getStatus() == TaskStatus.COMPLETED) {
                entry[1]++;
            }
        }

        List<MemberWorkload> workload = workloadMap.entrySet().stream()
                .map(entry -> {
                    User user = userRepository.findById(entry.getKey()).orElse(null);
                    return new MemberWorkload(
                            entry.getKey(),
                            user == null ? "Unknown" : user.getRealName(),
                            entry.getValue()[0],
                            entry.getValue()[1]
                    );
                })
                .toList();

        return new ProjectStatsResponse(rate, counts, workload);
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
