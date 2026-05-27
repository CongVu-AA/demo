package com.recruitment.controller;

import com.recruitment.dto.application.ApplicationRequest;
import com.recruitment.dto.application.ApplicationResponse;
import com.recruitment.dto.application.CandidateRejectRequest;
import com.recruitment.entity.User;
import com.recruitment.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    // CANDIDATE: apply for a job
    @PostMapping("/apply")
    public ResponseEntity<ApplicationResponse> apply(
            @RequestBody ApplicationRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(applicationService.apply(request, user));
    }

    // CANDIDATE: view my applications
    @GetMapping("/my")
    public ResponseEntity<List<ApplicationResponse>> getMyApplications(
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(applicationService.getMyApplications(user));
    }

    // CANDIDATE: withdraw an application
    @DeleteMapping("/{id}/withdraw")
    public ResponseEntity<Void> withdraw(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {
        applicationService.withdraw(id, user);
        return ResponseEntity.noContent().build();
    }

    // EMPLOYER: view applications for a specific job
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsForJob(
            @PathVariable Long jobId,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(applicationService.getApplicationsForJob(jobId, user));
    }

    // EMPLOYER: update application status (REVIEWING, ACCEPTED, REJECTED)
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal User user) {
        String status = body.get("status");
        String note = body.get("note");
        return ResponseEntity.ok(applicationService.updateStatus(id, status, note, user));
    }
    @PatchMapping("/{id}/reject-job")
    public ResponseEntity<ApplicationResponse> rejectJobOffer(
        @PathVariable Long id,
        @RequestBody CandidateRejectRequest request,
        @AuthenticationPrincipal User user
) {

    return ResponseEntity.ok(
            applicationService.rejectJobOffer(
                    id,
                    request.getReason(),
                    user
            )
    );
}
}
