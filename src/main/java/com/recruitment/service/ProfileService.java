package com.recruitment.service;

import com.recruitment.dto.candidate.CandidateProfileRequest;
import com.recruitment.dto.employer.EmployerProfileRequest;
import com.recruitment.entity.CandidateProfile;
import com.recruitment.entity.EmployerProfile;
import com.recruitment.entity.User;
import com.recruitment.exception.CustomException;
import com.recruitment.repository.CandidateProfileRepository;
import com.recruitment.repository.EmployerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final CandidateProfileRepository candidateProfileRepository;
    private final EmployerProfileRepository employerProfileRepository;

    public CandidateProfile getCandidateProfile(User user) {
        return candidateProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Candidate profile not found", HttpStatus.NOT_FOUND));
    }

    public EmployerProfile getEmployerProfile(User user) {
        return employerProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new CustomException("Employer profile not found", HttpStatus.NOT_FOUND));
    }

    @Transactional
    public CandidateProfile updateCandidateProfile(CandidateProfileRequest request, User user) {
        CandidateProfile profile = getCandidateProfile(user);
        profile.setFullName(request.getFullName());
        profile.setPhone(request.getPhone());
        profile.setAddress(request.getAddress());
        profile.setBio(request.getBio());
        profile.setSkills(request.getSkills());
        profile.setExperience(request.getExperience());
        profile.setEducation(request.getEducation());
        return candidateProfileRepository.save(profile);
    }

    @Transactional
    public EmployerProfile updateEmployerProfile(EmployerProfileRequest request, User user) {
        EmployerProfile profile = getEmployerProfile(user);
        profile.setCompanyName(request.getCompanyName());
        profile.setCompanyDescription(request.getCompanyDescription());
        profile.setWebsite(request.getWebsite());
        profile.setIndustry(request.getIndustry());
        profile.setAddress(request.getAddress());
        profile.setPhone(request.getPhone());
        return employerProfileRepository.save(profile);
    }

    @Transactional
    public CandidateProfile updateCandidateAvatar(String avatarUrl, User user) {
        CandidateProfile profile = getCandidateProfile(user);
        profile.setAvatarUrl(avatarUrl);
        return candidateProfileRepository.save(profile);
    }

    @Transactional
    public EmployerProfile updateCompanyLogo(String logoUrl, User user) {
        EmployerProfile profile = getEmployerProfile(user);
        profile.setLogoUrl(logoUrl);
        return employerProfileRepository.save(profile);
    }
}
