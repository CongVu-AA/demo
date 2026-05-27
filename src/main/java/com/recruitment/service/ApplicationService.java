package com.recruitment.service;

import com.recruitment.dto.application.ApplicationRequest;
import com.recruitment.dto.application.ApplicationResponse;
import com.recruitment.entity.*;
import com.recruitment.exception.CustomException;
import com.recruitment.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobPostingRepository jobRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final CvRepository cvRepository;
    private final EmployerProfileRepository employerProfileRepository;

    @Transactional
    public ApplicationResponse apply(ApplicationRequest request, User user) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Candidate profile not found", HttpStatus.NOT_FOUND));

        JobPosting job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new CustomException("Job not found", HttpStatus.NOT_FOUND));

        if (job.getStatus() != JobPosting.Status.ACTIVE) {
            throw new CustomException("Job is no longer active", HttpStatus.BAD_REQUEST);
        }

        if (applicationRepository.existsByJobIdAndCandidateId(job.getId(), candidate.getId())) {
            throw new CustomException("You have already applied to this job", HttpStatus.CONFLICT);
        }

        Cv cv = null;
        if (request.getCvId() != null) {
            cv = cvRepository.findByIdAndCandidateId(request.getCvId(), candidate.getId())
                    .orElseThrow(() -> new CustomException("CV not found", HttpStatus.NOT_FOUND));
        }

        Application application = Application.builder()
                .job(job)
                .candidate(candidate)
                .cv(cv)
                .coverLetter(request.getCoverLetter())
                .status(Application.Status.PENDING)
                .build();

        return ApplicationResponse.from(applicationRepository.save(application));
    }

    public List<ApplicationResponse> getMyApplications(User user) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Candidate profile not found", HttpStatus.NOT_FOUND));
        return applicationRepository.findByCandidateId(candidate.getId())
                .stream().map(ApplicationResponse::from).collect(Collectors.toList());
    }

    public List<ApplicationResponse> getApplicationsForJob(Long jobId, User user) {
        EmployerProfile employer = employerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Employer profile not found", HttpStatus.NOT_FOUND));
        JobPosting job = jobRepository.findById(jobId)
                .orElseThrow(() -> new CustomException("Job not found", HttpStatus.NOT_FOUND));
        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new CustomException("Not authorized", HttpStatus.FORBIDDEN);
        }
        return applicationRepository.findByJobId(jobId)
                .stream().map(ApplicationResponse::from).collect(Collectors.toList());
    }

    @Transactional
    public ApplicationResponse updateStatus(Long appId, String status, String note, User user) {
        EmployerProfile employer = employerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Employer profile not found", HttpStatus.NOT_FOUND));
        Application application = applicationRepository.findById(appId)
                .orElseThrow(() -> new CustomException("Application not found", HttpStatus.NOT_FOUND));
        if (!application.getJob().getEmployer().getId().equals(employer.getId())) {
            throw new CustomException("Not authorized", HttpStatus.FORBIDDEN);
        }
        application.setStatus(Application.Status.valueOf(status.toUpperCase()));
        application.setNote(note);
        return ApplicationResponse.from(applicationRepository.save(application));
    }

    @Transactional
    public void withdraw(Long appId, User user) {
        CandidateProfile candidate = candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Candidate profile not found", HttpStatus.NOT_FOUND));
        Application application = applicationRepository.findByIdAndCandidateId(appId, candidate.getId())
                .orElseThrow(() -> new CustomException("Application not found", HttpStatus.NOT_FOUND));
        if (application.getStatus() != Application.Status.PENDING) {
            throw new CustomException("Can only withdraw pending applications", HttpStatus.BAD_REQUEST);
        }
        applicationRepository.delete(application);
    }
    @Transactional
public ApplicationResponse rejectJobOffer(
        Long appId,
        String reason,
        User user
) {

    CandidateProfile candidate = candidateProfileRepository.findByUserId(user.getId())
            .orElseThrow(() ->
                    new CustomException("Candidate profile not found",
                            HttpStatus.NOT_FOUND));

    Application application = applicationRepository
            .findByIdAndCandidateId(appId, candidate.getId())
            .orElseThrow(() ->
                    new CustomException("Application not found",
                            HttpStatus.NOT_FOUND));

    if (application.getStatus() != Application.Status.ACCEPTED) {
        throw new CustomException(
                "Only accepted jobs can be rejected",
                HttpStatus.BAD_REQUEST
        );
    }

    application.setStatus(Application.Status.DECLINED_BY_CANDIDATE);
    application.setRejectReason(reason);
    application.setRejectedAt(java.time.LocalDateTime.now());

    return ApplicationResponse.from(
            applicationRepository.save(application)
    );
}
}
