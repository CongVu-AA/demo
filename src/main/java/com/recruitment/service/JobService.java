package com.recruitment.service;

import com.recruitment.dto.job.JobRequest;
import com.recruitment.dto.job.JobResponse;
import com.recruitment.entity.EmployerProfile;
import com.recruitment.entity.JobPosting;
import com.recruitment.entity.User;
import com.recruitment.exception.CustomException;
import com.recruitment.repository.EmployerProfileRepository;
import com.recruitment.repository.JobPostingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobPostingRepository jobRepository;
    private final EmployerProfileRepository employerProfileRepository;

public Page<JobResponse> searchJobs(
        String keyword,
        String location,
        String category,
        String jobType,
        Pageable pageable
) {
    return jobRepository.searchJobs(keyword, location, category, jobType, pageable)
            .map(JobResponse::from);
}

    public Page<JobResponse> getAllActiveJobs(Pageable pageable) {
        return jobRepository.findByStatus(JobPosting.Status.ACTIVE, pageable)
                .map(JobResponse::from);
    }

    public JobResponse getJobById(Long id) {
        JobPosting job = jobRepository.findById(id)
                .orElseThrow(() -> new CustomException("Job not found", HttpStatus.NOT_FOUND));
        return JobResponse.from(job);
    }

    public List<JobResponse> getMyJobs(User user) {
        EmployerProfile employer = employerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Employer profile not found", HttpStatus.NOT_FOUND));
        return jobRepository.findByEmployerId(employer.getId())
                .stream().map(JobResponse::from).collect(Collectors.toList());
    }

    @Transactional
    public JobResponse createJob(JobRequest request, User user) {
        EmployerProfile employer = employerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Employer profile not found", HttpStatus.NOT_FOUND));

        JobPosting job = JobPosting.builder()
                .employer(employer)
                .title(request.getTitle())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .location(request.getLocation())
                .salary(request.getSalary())
                .jobType(request.getJobType())
                .category(request.getCategory())
                .expiredAt(request.getExpiredAt())
                .status(JobPosting.Status.ACTIVE)
                .build();

        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional
    public JobResponse updateJob(Long id, JobRequest request, User user) {
        JobPosting job = getJobOwnedByUser(id, user);

        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setLocation(request.getLocation());
        job.setSalary(request.getSalary());
        job.setJobType(request.getJobType());
        job.setCategory(request.getCategory());
        job.setExpiredAt(request.getExpiredAt());

        return JobResponse.from(jobRepository.save(job));
    }

    @Transactional
    public void deleteJob(Long id, User user) {
        JobPosting job = getJobOwnedByUser(id, user);
        jobRepository.delete(job);
    }

    @Transactional
    public JobResponse closeJob(Long id, User user) {
        JobPosting job = getJobOwnedByUser(id, user);
        job.setStatus(JobPosting.Status.CLOSED);
        return JobResponse.from(jobRepository.save(job));
    }

    private JobPosting getJobOwnedByUser(Long jobId, User user) {
        EmployerProfile employer = employerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Employer profile not found", HttpStatus.NOT_FOUND));
        JobPosting job = jobRepository.findById(jobId)
                .orElseThrow(() -> new CustomException("Job not found", HttpStatus.NOT_FOUND));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new CustomException("Not authorized to modify this job", HttpStatus.FORBIDDEN);
        }
        return job;
    }
}
