package com.javahire.repository;

import com.javahire.domain.Job;
import com.javahire.domain.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

    List<Job> findByPostedByIdOrderByCreatedAtDesc(Long userId);

    List<Job> findAllByOrderByCreatedAtDesc();

    Page<Job> findByStatusOrderByFeaturedDescCreatedAtDesc(JobStatus status, Pageable pageable);

    List<Job> findTop6ByStatusAndFeaturedTrueOrderByCreatedAtDesc(JobStatus status);

    List<Job> findByStatusAndExpiresAtBefore(JobStatus status, LocalDate date);

    long countByStatus(JobStatus status);

    long countByPostedById(Long userId);

    boolean existsByExternalSourceAndExternalId(String externalSource, String externalId);

    long countByStatusAndExternalSourceIsNotNull(JobStatus status);

    @Query("SELECT j.category, COUNT(j) FROM Job j WHERE j.status = :status GROUP BY j.category ORDER BY COUNT(j) DESC")
    List<Object[]> countByCategoryForStatus(@Param("status") JobStatus status);

    @Query("SELECT DISTINCT j.category FROM Job j WHERE j.status = :status ORDER BY j.category ASC")
    List<String> findDistinctCategories(@Param("status") JobStatus status);

    @Query("SELECT j.employmentType, COUNT(j) FROM Job j WHERE j.status = :status GROUP BY j.employmentType")
    List<Object[]> countByEmploymentType(@Param("status") JobStatus status);
}
