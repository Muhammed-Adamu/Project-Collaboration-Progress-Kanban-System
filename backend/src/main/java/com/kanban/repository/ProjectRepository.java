package com.kanban.repository;

import com.kanban.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByLeaderId(Long leaderId);

    boolean existsByIdAndLeaderId(Long id, Long leaderId);

    List<Project> findByLeaderIdAndDeletedTrue(Long leaderId);
}
