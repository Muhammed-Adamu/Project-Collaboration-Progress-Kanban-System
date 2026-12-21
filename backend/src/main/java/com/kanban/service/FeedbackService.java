package com.kanban.service;

import com.kanban.dto.FeedbackRequest;
import com.kanban.dto.FeedbackResponse;
import com.kanban.entity.AdvisorFeedback;
import com.kanban.entity.ProjectMember;
import com.kanban.entity.ProjectRole;
import com.kanban.entity.User;
import com.kanban.exception.ForbiddenException;
import com.kanban.exception.ProjectNotFoundException;
import com.kanban.repository.AdvisorFeedbackRepository;
import com.kanban.repository.ProjectMemberRepository;
import com.kanban.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FeedbackService {

    private final AdvisorFeedbackRepository feedbackRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserRepository userRepository;

    public FeedbackService(AdvisorFeedbackRepository feedbackRepository,
                           ProjectMemberRepository memberRepository,
                           UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public FeedbackResponse add(Long projectId, Long advisorId, FeedbackRequest request) {
        requireAdvisor(projectId, advisorId);
        AdvisorFeedback feedback = new AdvisorFeedback();
        feedback.setProjectId(projectId);
        feedback.setAdvisorId(advisorId);
        feedback.setContent(request.content());
        feedbackRepository.save(feedback);
        return toResponse(feedback);
    }

    public List<FeedbackResponse> list(Long projectId, Long userId) {
        requireMembership(projectId, userId);
        return feedbackRepository.findByProjectIdOrderByCreatedAtDesc(projectId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void delete(Long projectId, Long feedbackId, Long userId) {
        AdvisorFeedback feedback = feedbackRepository.findById(feedbackId)
                .orElseThrow(() -> new ProjectNotFoundException("Feedback not found"));
        boolean leader = isLeader(projectId, userId);
        if (!leader && !feedback.getAdvisorId().equals(userId)) {
            throw new ForbiddenException("Only the advisor or team leader can delete this feedback");
        }
        feedbackRepository.delete(feedback);
    }

    private void requireAdvisor(Long projectId, Long userId) {
        ProjectMember membership = memberRepository.findByProjectIdAndUserId(projectId, userId)
                .orElseThrow(() -> new ForbiddenException("You are not a member of this project"));
        if (membership.getRole() != ProjectRole.ADVISOR) {
            throw new ForbiddenException("Only a faculty advisor can leave feedback");
        }
    }

    private void requireMembership(Long projectId, Long userId) {
        if (!memberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new ForbiddenException("You are not a member of this project");
        }
    }

    private boolean isLeader(Long projectId, Long userId) {
        return memberRepository.findByProjectIdAndUserId(projectId, userId)
                .map(ProjectMember::getRole)
                .filter(role -> role == ProjectRole.LEADER)
                .isPresent();
    }

    private FeedbackResponse toResponse(AdvisorFeedback feedback) {
        String advisorName = userRepository.findById(feedback.getAdvisorId())
                .map(User::getRealName)
                .orElse("Unknown");
        return new FeedbackResponse(
                feedback.getId(),
                feedback.getProjectId(),
                feedback.getAdvisorId(),
                advisorName,
                feedback.getContent(),
                feedback.getCreatedAt()
        );
    }
}
