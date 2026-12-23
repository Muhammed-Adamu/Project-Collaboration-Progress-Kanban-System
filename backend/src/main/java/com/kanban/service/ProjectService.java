package com.kanban.service;

import com.kanban.dto.AddMemberRequest;
import com.kanban.dto.ProjectMemberResponse;
import com.kanban.dto.ProjectRequest;
import com.kanban.dto.ProjectResponse;
import com.kanban.entity.Project;
import com.kanban.entity.ProjectMember;
import com.kanban.entity.ProjectRole;
import com.kanban.entity.User;
import com.kanban.exception.ForbiddenException;
import com.kanban.exception.ProjectNotFoundException;
import com.kanban.repository.ProjectMemberRepository;
import com.kanban.repository.ProjectRepository;
import com.kanban.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ProjectService(ProjectRepository projectRepository,
                          ProjectMemberRepository memberRepository,
                          UserRepository userRepository,
                          NotificationService notificationService) {
        this.projectRepository = projectRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public ProjectResponse create(Long leaderId, ProjectRequest request) {
        Project project = new Project();
        project.setName(request.name());
        project.setDescription(request.description());
        project.setLeaderId(leaderId);
        projectRepository.save(project);

        ProjectMember leaderMembership = new ProjectMember();
        leaderMembership.setProjectId(project.getId());
        leaderMembership.setUserId(leaderId);
        leaderMembership.setRole(ProjectRole.LEADER);
        memberRepository.save(leaderMembership);

        return toResponse(project);
    }

    public List<ProjectResponse> listForUser(Long userId) {
        Set<Long> projectIds = memberRepository.findByUserId(userId).stream()
                .map(ProjectMember::getProjectId)
                .collect(Collectors.toSet());
        projectIds.addAll(projectRepository.findByLeaderId(userId).stream()
                .map(Project::getId)
                .toList());
        return projectRepository.findAllById(projectIds).stream()
                .filter(project -> !project.isDeleted())
                .map(this::toResponse)
                .toList();
    }

    public ProjectResponse get(Long projectId, Long userId) {
        requireMembership(projectId, userId);
        return toResponse(projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found")));
    }

    @Transactional
    public ProjectResponse update(Long projectId, Long userId, ProjectRequest request) {
        requireLeader(projectId, userId);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));
        project.setName(request.name());
        project.setDescription(request.description());
        projectRepository.save(project);
        return toResponse(project);
    }

    @Transactional
    public void softDelete(Long projectId, Long userId) {
        requireLeader(projectId, userId);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));
        project.setDeleted(true);
        projectRepository.save(project);
    }

    public List<ProjectResponse> listTrash(Long userId) {
        return projectRepository.findByLeaderIdAndDeletedTrue(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void restore(Long projectId, Long userId) {
        requireLeader(projectId, userId);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));
        project.setDeleted(false);
        projectRepository.save(project);
    }

    @Transactional
    public void permanentDelete(Long projectId, Long userId) {
        requireLeader(projectId, userId);
        memberRepository.deleteByProjectId(projectId);
        projectRepository.deleteById(projectId);
    }

    public List<ProjectMemberResponse> members(Long projectId, Long userId) {
        requireMembership(projectId, userId);
        return memberRepository.findByProjectId(projectId).stream()
                .map(this::toMemberResponse)
                .toList();
    }

    @Transactional
    public ProjectMemberResponse addMember(Long projectId, Long requesterId, AddMemberRequest request) {
        requireLeader(projectId, requesterId);
        if (memberRepository.existsByProjectIdAndUserId(projectId, request.userId())) {
            throw new IllegalArgumentException("User is already a member of this project");
        }
        ProjectMember membership = new ProjectMember();
        membership.setProjectId(projectId);
        membership.setUserId(request.userId());
        membership.setRole(request.role());
        memberRepository.save(membership);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));
        notificationService.notify(request.userId(), "You were added to project " + project.getName() + " as " + request.role(), projectId);
        return toMemberResponse(membership);
    }

    @Transactional
    public ProjectMemberResponse updateRole(Long projectId, Long requesterId, Long memberUserId, ProjectRole role) {
        requireLeader(projectId, requesterId);
        ProjectMember membership = memberRepository.findByProjectIdAndUserId(projectId, memberUserId)
                .orElseThrow(() -> new ProjectNotFoundException("Member not found"));
        membership.setRole(role);
        memberRepository.save(membership);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));
        notificationService.notify(memberUserId, "Your role in project " + project.getName() + " was changed to " + role, projectId);
        return toMemberResponse(membership);
    }

    @Transactional
    public void removeMember(Long projectId, Long requesterId, Long memberUserId) {
        requireLeader(projectId, requesterId);
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));
        if (project.getLeaderId().equals(memberUserId)) {
            throw new IllegalArgumentException("The project leader cannot be removed");
        }
        memberRepository.deleteByProjectIdAndUserId(projectId, memberUserId);
    }

    private void requireLeader(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));
        if (!project.getLeaderId().equals(userId)) {
            throw new ForbiddenException("Only the team leader can perform this action");
        }
    }

    private void requireMembership(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ProjectNotFoundException("Project not found"));
        if (project.isDeleted()) {
            throw new ProjectNotFoundException("Project not found");
        }
        if (!memberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new ForbiddenException("You are not a member of this project");
        }
    }

    private ProjectResponse toResponse(Project project) {
        String leaderName = userRepository.findById(project.getLeaderId())
                .map(User::getRealName)
                .orElse("Unknown");
        long memberCount = memberRepository.countByProjectId(project.getId());
        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getDescription(),
                project.getLeaderId(),
                leaderName,
                memberCount,
                project.getCreatedAt()
        );
    }

    private ProjectMemberResponse toMemberResponse(ProjectMember membership) {
        User user = userRepository.findById(membership.getUserId())
                .orElseThrow(() -> new ProjectNotFoundException("User not found"));
        return new ProjectMemberResponse(
                membership.getId(),
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                membership.getRole(),
                membership.getJoinedAt()
        );
    }
}
