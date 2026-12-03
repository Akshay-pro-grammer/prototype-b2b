package com.deloitte.benchmatcher.repository;

import com.deloitte.benchmatcher.entity.ProjectRequirement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProjectRequirementRepository extends JpaRepository<ProjectRequirement, Long> {
    List<ProjectRequirement> findAllByOrderByCreatedAtDesc();
}