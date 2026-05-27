package com.recruitment.dto.job;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobRequest {
    @NotBlank
    private String title;

    @NotBlank
    private String description;

    private String requirements;
    private String location;
    private String salary;
    private String jobType;
    private String category;
    private LocalDateTime expiredAt;
}
