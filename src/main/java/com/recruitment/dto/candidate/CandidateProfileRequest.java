package com.recruitment.dto.candidate;

import lombok.Data;

@Data
public class CandidateProfileRequest {
    private String fullName;
    private String phone;
    private String address;
    private String bio;
    private String skills;
    private String experience;
    private String education;
}
