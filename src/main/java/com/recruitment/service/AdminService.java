package com.recruitment.service;

import com.recruitment.dto.admin.JobStatisticResponse;
import com.recruitment.entity.JobPosting;
import com.recruitment.entity.User;
import com.recruitment.exception.CustomException;
import com.recruitment.repository.JobPostingRepository;
import com.recruitment.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.recruitment.dto.job.JobResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final JobPostingRepository jobRepository;

    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public Map<String, Long> getDashboardStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalJobs", jobRepository.count());
        stats.put("activeJobs", jobRepository.countByStatus(JobPosting.Status.ACTIVE));
        return stats;
    }
    public Page<JobResponse> getAllJobs(Pageable pageable) {
    return jobRepository.findAll(pageable)
            .map(JobResponse::from);
    }

    @Transactional
    public User toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
        user.setEnabled(!user.isEnabled());
        return userRepository.save(user);
    }

    @Transactional
    public JobPosting approveJob(Long jobId) {
        JobPosting job = jobRepository.findById(jobId)
                .orElseThrow(() -> new CustomException("Job not found", HttpStatus.NOT_FOUND));
        job.setStatus(JobPosting.Status.ACTIVE);
        return jobRepository.save(job);
    }

    @Transactional
    public JobPosting rejectJob(Long jobId) {
        JobPosting job = jobRepository.findById(jobId)
                .orElseThrow(() -> new CustomException("Job not found", HttpStatus.NOT_FOUND));

        job.setStatus(JobPosting.Status.CLOSED);
        job.setClosedAt(LocalDateTime.now());

        return jobRepository.save(job);
    }

    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CustomException("User not found", HttpStatus.NOT_FOUND));
        userRepository.delete(user);
    }
            public Map<String, Object> getJobStatistics(LocalDate from, LocalDate to) {
                LocalDateTime fromDate = from.atStartOfDay();
                LocalDateTime toDate = to.atTime(23, 59, 59);

                List<JobPosting> jobs = jobRepository.findByCreatedAtBetween(fromDate, toDate);

                long totalPosted = jobs.size();

                long activeJobs = jobs.stream()
                        .filter(j -> j.getStatus() == JobPosting.Status.ACTIVE)
                        .count();

                long closedJobs = jobs.stream()
                        .filter(j -> j.getStatus() == JobPosting.Status.CLOSED)
                        .count();

                long pendingJobs = jobs.stream()
                        .filter(j -> j.getStatus() == JobPosting.Status.PENDING)
                        .count();

                Map<String, Object> result = new HashMap<>();
                result.put("totalPosted", totalPosted);
                result.put("activeJobs", activeJobs);
                result.put("totalClosed", closedJobs);
                result.put("pendingJobs", pendingJobs);

                return result;
    }
}
