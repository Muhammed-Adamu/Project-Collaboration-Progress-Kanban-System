package com.kanban.repository;

import com.kanban.entity.AdvisorFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdvisorFeedbackRepository extends JpaRepository<AdvisorFeedback, Long> {

    List<AdvisorFeedback> findByProjectIdOrderByCreatedAtDesc(Long projectId);
}
