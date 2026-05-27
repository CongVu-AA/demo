package com.recruitment.controller;

import com.recruitment.dto.candidate.CandidateProfileRequest;
import com.recruitment.dto.employer.EmployerProfileRequest;
import com.recruitment.entity.CandidateProfile;
import com.recruitment.entity.EmployerProfile;
import com.recruitment.entity.User;
import com.recruitment.exception.CustomException;
import com.recruitment.service.FileStorageService;
import com.recruitment.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final FileStorageService fileStorageService;

    // ==================== CANDIDATE ====================

    @GetMapping("/candidate")
    public ResponseEntity<CandidateProfile> getCandidateProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(profileService.getCandidateProfile(user));
    }

    @PutMapping("/candidate")
    public ResponseEntity<CandidateProfile> updateCandidateProfile(
            @RequestBody CandidateProfileRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(profileService.updateCandidateProfile(request, user));
    }

    @PostMapping("/candidate/avatar")
    public ResponseEntity<CandidateProfile> uploadAvatar(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User user) {

        if (!fileStorageService.isValidFileType(file, "image/jpeg", "image/png", "image/webp")) {
            throw new CustomException("Only JPEG, PNG, or WEBP images are allowed", HttpStatus.BAD_REQUEST);
        }
        String path = fileStorageService.storeFile(file, "avatars");
        return ResponseEntity.ok(profileService.updateCandidateAvatar(path, user));
    }

    // ==================== EMPLOYER ====================

    @GetMapping("/employer")
    public ResponseEntity<EmployerProfile> getEmployerProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(profileService.getEmployerProfile(user));
    }

    @PutMapping("/employer")
    public ResponseEntity<EmployerProfile> updateEmployerProfile(
            @RequestBody EmployerProfileRequest request,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(profileService.updateEmployerProfile(request, user));
    }

    @PostMapping("/employer/logo")
    public ResponseEntity<EmployerProfile> uploadLogo(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal User user) {

        if (!fileStorageService.isValidFileType(file, "image/jpeg", "image/png", "image/webp")) {
            throw new CustomException("Only JPEG, PNG, or WEBP images are allowed", HttpStatus.BAD_REQUEST);
        }
        String path = fileStorageService.storeFile(file, "logos");
        return ResponseEntity.ok(profileService.updateCompanyLogo(path, user));
    }
}
