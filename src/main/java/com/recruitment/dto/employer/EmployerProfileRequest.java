package com.recruitment.dto.employer;

import lombok.Data;

@Data
public class EmployerProfileRequest {
    private String companyName;
    private String companyDescription;
    private String website;
    private String industry;
    private String address;
    private String phone;
}
