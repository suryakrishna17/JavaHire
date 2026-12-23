package com.javahire.service;

import com.javahire.domain.Job;
import com.javahire.domain.SavedJob;
import com.javahire.domain.User;
import com.javahire.repository.JobRepository;
import com.javahire.repository.SavedJobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class SavedJobService {

    private final SavedJobRepository savedJobRepository;
    private final JobRepository jobRepository;

    public SavedJobService(SavedJobRepository savedJobRepository, JobRepository jobRepository) {
        this.savedJobRepository = savedJobRepository;
        this.jobRepository = jobRepository;
    }

    @Transactional
    public boolean toggle(User user, Long jobId) {
        return savedJobRepository.findByUserIdAndJobId(user.getId(), jobId)
                .map(existing -> {
                    savedJobRepository.delete(existing);
                    return false;
                })
                .orElseGet(() -> {
                    Job job = jobRepository.findById(jobId)
                            .orElseThrow(() -> ResourceException.notFound("Job not found."));
                    savedJobRepository.save(new SavedJob(user, job));
                    return true;
                });
    }

    @Transactional(readOnly = true)
    public boolean isSaved(Long userId, Long jobId) {
        return savedJobRepository.existsByUserIdAndJobId(userId, jobId);
    }

    @Transactional(readOnly = true)
    public Set<Long> savedJobIds(Long userId) {
        return savedJobRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(s -> s.getJob().getId())
                .collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public List<SavedJob> findForUser(Long userId) {
        return savedJobRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
}
