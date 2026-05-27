package com.recruitment.controller;

import com.recruitment.entity.JobPosting;
import com.recruitment.entity.User;
import com.recruitment.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.recruitment.dto.job.JobResponse;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Long>> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @GetMapping("/users")
    public ResponseEntity<Page<User>> getAllUsers(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(adminService.getAllUsers(pageable));
    }

    @PatchMapping("/users/{id}/toggle-status")
    public ResponseEntity<User> toggleUserStatus(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleUserStatus(id));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/jobs/{id}/approve")
    public ResponseEntity<JobPosting> approveJob(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.approveJob(id));
    }

    @PatchMapping("/jobs/{id}/reject")
    public ResponseEntity<JobPosting> rejectJob(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.rejectJob(id));
    }
    @GetMapping("/job-statistics")
    public ResponseEntity<?> getJobStatistics(
        @RequestParam LocalDate from,
        @RequestParam LocalDate to
) {
    return ResponseEntity.ok(
            adminService.getJobStatistics(from, to)
    );
}
@GetMapping("/jobs")
public ResponseEntity<Page<JobResponse>> getAllJobs(
        @PageableDefault(size = 100) Pageable pageable) {
    return ResponseEntity.ok(adminService.getAllJobs(pageable));
}
}
