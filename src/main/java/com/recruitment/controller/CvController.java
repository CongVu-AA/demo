package com.recruitment.controller;

import com.recruitment.entity.Cv;
import com.recruitment.entity.User;
import com.recruitment.exception.CustomException;
import com.recruitment.repository.CandidateProfileRepository;
import com.recruitment.repository.CvRepository;
import com.recruitment.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/cvs")
@RequiredArgsConstructor
public class CvController {

    private final CvRepository cvRepository;
    private final CandidateProfileRepository candidateProfileRepository;
    private final FileStorageService fileStorageService;

    @GetMapping
    public ResponseEntity<List<Cv>> getMyCvs(@AuthenticationPrincipal User user) {
        var candidate = candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Candidate profile not found", HttpStatus.NOT_FOUND));
        return ResponseEntity.ok(cvRepository.findByCandidateId(candidate.getId()));
    }

    @PostMapping("/upload")
    public ResponseEntity<Cv> uploadCv(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "isDefault", defaultValue = "false") boolean isDefault,
            @AuthenticationPrincipal User user) {

        if (!fileStorageService.isValidFileType(file,
                "application/pdf",
                "application/msword",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document")) {
            throw new CustomException("Only PDF and Word documents are allowed", HttpStatus.BAD_REQUEST);
        }

        var candidate = candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Candidate profile not found", HttpStatus.NOT_FOUND));

        // If setting as default, unset all others
        if (isDefault) {
            cvRepository.findByCandidateIdAndIsDefaultTrue(candidate.getId())
                    .ifPresent(existing -> {
                        existing.setDefault(false);
                        cvRepository.save(existing);
                    });
        }

        String filePath = fileStorageService.storeFile(file, "cvs");

        Cv cv = Cv.builder()
                .candidate(candidate)
                .fileName(file.getOriginalFilename())
                .filePath(filePath)
                .fileType(file.getContentType())
                .isDefault(isDefault)
                .build();

        return ResponseEntity.ok(cvRepository.save(cv));
    }

    @PatchMapping("/{id}/set-default")
    public ResponseEntity<Cv> setDefault(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {

        var candidate = candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Candidate profile not found", HttpStatus.NOT_FOUND));

        // Unset current default
        cvRepository.findByCandidateIdAndIsDefaultTrue(candidate.getId())
                .ifPresent(existing -> {
                    existing.setDefault(false);
                    cvRepository.save(existing);
                });

        Cv cv = cvRepository.findByIdAndCandidateId(id, candidate.getId())
                .orElseThrow(() -> new CustomException("CV not found", HttpStatus.NOT_FOUND));
        cv.setDefault(true);
        return ResponseEntity.ok(cvRepository.save(cv));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCv(
            @PathVariable Long id,
            @AuthenticationPrincipal User user) {

        var candidate = candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Candidate profile not found", HttpStatus.NOT_FOUND));

        Cv cv = cvRepository.findByIdAndCandidateId(id, candidate.getId())
                .orElseThrow(() -> new CustomException("CV not found", HttpStatus.NOT_FOUND));

        fileStorageService.deleteFile(cv.getFilePath());
        cvRepository.delete(cv);
        return ResponseEntity.noContent().build();
    }
}
