package com.recruitment.dto.application;

import com.recruitment.entity.Application;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApplicationResponse {
    private Long id;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private Long candidateId;
    private String candidateName;
    private String candidateEmail;
    private String cvFileName;
    private String coverLetter;
    private Application.Status status;
    private String note;
    private LocalDateTime appliedAt;
    private Long cvId;
    private String cvFilePath;
    private String rejectReason;
    private LocalDateTime rejectedAt;

    public static ApplicationResponse from(Application app) {
        ApplicationResponse res = new ApplicationResponse();
        res.setRejectReason(app.getRejectReason());
        res.setRejectedAt(app.getRejectedAt());
        res.setId(app.getId());
        res.setCoverLetter(app.getCoverLetter());
        res.setStatus(app.getStatus());
        res.setNote(app.getNote());
        res.setAppliedAt(app.getAppliedAt());
        if (app.getJob() != null) {
            res.setJobId(app.getJob().getId());
            res.setJobTitle(app.getJob().getTitle());
            if (app.getJob().getEmployer() != null)
                res.setCompanyName(app.getJob().getEmployer().getCompanyName());
        }
        if (app.getCandidate() != null) {
            res.setCandidateId(app.getCandidate().getId());
            res.setCandidateName(app.getCandidate().getFullName());
            if (app.getCandidate().getUser() != null)
                res.setCandidateEmail(app.getCandidate().getUser().getEmail());
        }
        if (app.getCv() != null) {
        res.setCvId(app.getCv().getId());
        res.setCvFileName(app.getCv().getFileName());
        res.setCvFilePath(app.getCv().getFilePath());
        }
        return res;
        
    }
}
