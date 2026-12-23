package com.kanban.service;

import com.kanban.dto.DashboardSummary;
import com.kanban.entity.Project;
import com.kanban.entity.ProjectMember;
import com.kanban.entity.Task;
import com.kanban.entity.TaskStatus;
import com.kanban.repository.ProjectMemberRepository;
import com.kanban.repository.ProjectRepository;
import com.kanban.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final ProjectMemberRepository memberRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;

    public DashboardService(ProjectMemberRepository memberRepository,
                            ProjectRepository projectRepository,
                            TaskRepository taskRepository) {
        this.memberRepository = memberRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
    }

    public DashboardSummary summary(Long userId) {
        Set<Long> projectIds = memberRepository.findByUserId(userId).stream()
                .map(ProjectMember::getProjectId)
                .collect(Collectors.toSet());
        long activeProjects = projectRepository.findAllById(projectIds).stream()
                .filter(project -> !project.isDeleted())
                .count();

        List<Task> myTasks = taskRepository.findByAssigneeIdOrderByDueDateAsc(userId);
        long completed = myTasks.stream()
                .filter(task -> task.getStatus() == TaskStatus.COMPLETED)
                .count();
        long overdue = myTasks.stream()
                .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
                .filter(task -> task.getDueDate().isBefore(LocalDate.now()))
                .count();
        long open = myTasks.stream()
                .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
                .count();

        return new DashboardSummary(activeProjects, open, completed, overdue);
    }
}
