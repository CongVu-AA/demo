package com.recruitment.dto.application;

import lombok.Data;

@Data
public class ApplicationRequest {
    private Long jobId;
    private Long cvId;
    private String coverLetter;
}
