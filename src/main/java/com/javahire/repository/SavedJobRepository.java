package com.javahire.repository;

import com.javahire.domain.SavedJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {
    Optional<SavedJob> findByUserIdAndJobId(Long userId, Long jobId);
    boolean existsByUserIdAndJobId(Long userId, Long jobId);
    List<SavedJob> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByUserId(Long userId);
}
