package com.javahire.repository;

import com.javahire.domain.ApplicationStatus;
import com.javahire.domain.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    Optional<JobApplication> findByJobIdAndApplicantId(Long jobId, Long applicantId);

    boolean existsByJobIdAndApplicantId(Long jobId, Long applicantId);

    List<JobApplication> findByApplicantIdOrderByAppliedAtDesc(Long applicantId);

    List<JobApplication> findByJobIdOrderByAppliedAtDesc(Long jobId);

    long countByJobId(Long jobId);

    long countByApplicantId(Long applicantId);

    long countByStatus(ApplicationStatus status);

    @Query("SELECT COUNT(a) FROM JobApplication a WHERE a.job.postedBy.id = :recruiterId")
    long countForRecruiter(@Param("recruiterId") Long recruiterId);

    @Query("SELECT COUNT(a) FROM JobApplication a WHERE a.job.postedBy.id = :recruiterId AND a.status = :status")
    long countForRecruiterByStatus(@Param("recruiterId") Long recruiterId, @Param("status") ApplicationStatus status);

    @Query("SELECT a.status, COUNT(a) FROM JobApplication a GROUP BY a.status")
    List<Object[]> countGroupedByStatus();
}
