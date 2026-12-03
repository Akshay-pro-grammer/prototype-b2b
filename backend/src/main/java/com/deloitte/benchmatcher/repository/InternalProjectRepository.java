package com.deloitte.benchmatcher.repository;

import com.deloitte.benchmatcher.entity.InternalProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InternalProjectRepository extends JpaRepository<InternalProject, Long> {
    List<InternalProject> findAll();
}