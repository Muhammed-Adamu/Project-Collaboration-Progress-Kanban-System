package com.kanban.service;

import com.kanban.dto.StatusUpdateRequest;
import com.kanban.dto.TaskRequest;
import com.kanban.dto.MemberWorkload;
import com.kanban.dto.MyTaskResponse;
import com.kanban.dto.ProjectStatsResponse;
import com.kanban.dto.TaskActivityResponse;
import com.kanban.dto.TaskResponse;
import com.kanban.entity.Project;
import com.kanban.entity.ProjectMember;
import com.kanban.entity.ProjectRole;
import com.kanban.entity.Task;
import com.kanban.entity.TaskActivity;
import com.kanban.entity.TaskPriority;
import com.kanban.entity.TaskStatus;
import com.kanban.entity.User;
import com.kanban.exception.ForbiddenException;
import com.kanban.exception.ProjectNotFoundException;
import com.kanban.repository.ProjectMemberRepository;
import com.kanban.repository.ProjectRepository;
import com.kanban.repository.TaskActivityRepository;
import com.kanban.repository.TaskRepository;
import com.kanban.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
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
    private final TaskActivityRepository taskActivityRepository;

    public TaskService(TaskRepository taskRepository,
                       ProjectMemberRepository memberRepository,
                       UserRepository userRepository,
                       ProjectRepository projectRepository,
                       NotificationService notificationService,
                       TaskActivityRepository taskActivityRepository) {
        this.taskRepository = taskRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.notificationService = notificationService;
        this.taskActivityRepository = taskActivityRepository;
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
        task.setPriority(request.priority() == null ? TaskPriority.MEDIUM : request.priority());
        taskRepository.save(task);
        log(task.getId(), projectId, creatorId, "CREATED", "", TaskStatus.TODO.name());
        if (!task.getAssigneeId().equals(creatorId)) {
            notificationService.notify(task.getAssigneeId(), "You were assigned a task: " + task.getTitle(), projectId);
        }
        return toResponse(task);
    }

    public List<TaskResponse> list(Long projectId, Long userId) {
        requireMembership(projectId, userId);
        List<Task> tasks = new ArrayList<>(taskRepository.findByProjectIdOrderByCreatedAtAsc(projectId));
        tasks.sort(Comparator.comparingInt((Task task) -> priorityRank(task.getPriority()))
                .thenComparing(Task::getCreatedAt));
        return tasks.stream()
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
        TaskStatus oldStatus = task.getStatus();
        task.setStatus(request.status());
        if (request.status() == TaskStatus.COMPLETED) {
            task.setCompletedAt(LocalDateTime.now());
        } else {
            task.setCompletedAt(null);
        }
        task.setUpdatedAt(Instant.now());
        taskRepository.save(task);
        log(task.getId(), projectId, userId, "STATUS_CHANGED", oldStatus.name(), request.status().name());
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

    @Transactional
    public TaskResponse reassign(Long projectId, Long taskId, Long actorId, Long newAssigneeId) {
        requireLeader(projectId, actorId);
        if (!memberRepository.existsByProjectIdAndUserId(projectId, newAssigneeId)) {
            throw new IllegalArgumentException("Assignee is not a member of this project");
        }
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ProjectNotFoundException("Task not found"));
        String oldName = userName(task.getAssigneeId());
        String newName = userName(newAssigneeId);
        task.setAssigneeId(newAssigneeId);
        task.setUpdatedAt(Instant.now());
        taskRepository.save(task);
        log(task.getId(), projectId, actorId, "ASSIGNEE_CHANGED", oldName, newName);
        return toResponse(task);
    }

    public List<TaskActivityResponse> activities(Long projectId, Long taskId, Long userId) {
        requireMembership(projectId, userId);
        return taskActivityRepository.findByTaskIdOrderByCreatedAtDesc(taskId).stream()
                .map(this::toActivityResponse)
                .toList();
    }

    private TaskActivityResponse toActivityResponse(TaskActivity activity) {
        return new TaskActivityResponse(
                activity.getId(),
                userName(activity.getUserId()),
                activity.getAction(),
                activity.getFromValue(),
                activity.getToValue(),
                activity.getCreatedAt()
        );
    }

    private void log(Long taskId, Long projectId, Long actorId, String action, String fromValue, String toValue) {
        TaskActivity activity = new TaskActivity();
        activity.setTaskId(taskId);
        activity.setProjectId(projectId);
        activity.setUserId(actorId);
        activity.setAction(action);
        activity.setFromValue(fromValue);
        activity.setToValue(toValue);
        taskActivityRepository.save(activity);
    }

    private String userName(Long userId) {
        return userRepository.findById(userId).map(User::getRealName).orElse("Unknown");
    }

    private int priorityRank(TaskPriority priority) {
        if (priority == null) return 1;
        return switch (priority) {
            case HIGH -> 0;
            case MEDIUM -> 1;
            case LOW -> 2;
        };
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
                task.getPriority(),
                task.getStartDate(),
                task.getDueDate(),
                task.getCompletedAt(),
                overdue,
                task.getCreatedAt()
        );
    }
}
