package com.recruitment.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class JobStatisticResponse {
    private String date;
    private Long total;
}