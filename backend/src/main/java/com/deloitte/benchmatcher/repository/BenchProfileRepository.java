package com.deloitte.benchmatcher.repository;

import com.deloitte.benchmatcher.entity.BenchProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface BenchProfileRepository extends JpaRepository<BenchProfile, Long> {

    Optional<BenchProfile> findByEmployeeId(String employeeId);

    Optional<BenchProfile> findByEmail(String email);

    List<BenchProfile> findByStatus(String status);

    List<BenchProfile> findByStatusAndIsVerifiedTrue(String status);

    List<BenchProfile> findByStatusAndIsVerifiedFalse(String status);

    @Query("SELECT b FROM BenchProfile b WHERE b.status = :status ORDER BY b.updatedAt DESC")
    List<BenchProfile> findByStatusOrderByUpdatedAtDesc(String status);
}