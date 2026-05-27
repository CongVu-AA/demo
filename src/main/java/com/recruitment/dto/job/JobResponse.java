package com.recruitment.dto.job;

import com.recruitment.entity.JobPosting;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobResponse {
    private Long id;
    private String title;
    private String description;
    private String requirements;
    private String location;
    private String salary;
    private String jobType;
    private String category;
    private JobPosting.Status status;
    private LocalDateTime createdAt;
    private LocalDateTime expiredAt;

    // Employer info
    private Long employerId;
    private String companyName;
    private String companyLogoUrl;

    public static JobResponse from(JobPosting job) {
        JobResponse res = new JobResponse();
        res.setId(job.getId());
        res.setTitle(job.getTitle());
        res.setDescription(job.getDescription());
        res.setRequirements(job.getRequirements());
        res.setLocation(job.getLocation());
        res.setSalary(job.getSalary());
        res.setJobType(job.getJobType());
        res.setCategory(job.getCategory());
        res.setStatus(job.getStatus());
        res.setCreatedAt(job.getCreatedAt());
        res.setExpiredAt(job.getExpiredAt());
        if (job.getEmployer() != null) {
            res.setEmployerId(job.getEmployer().getId());
            res.setCompanyName(job.getEmployer().getCompanyName());
            res.setCompanyLogoUrl(job.getEmployer().getLogoUrl());
        }
        return res;
    }
}
