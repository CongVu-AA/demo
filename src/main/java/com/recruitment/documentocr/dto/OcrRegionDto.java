package com.recruitment.documentocr.dto;

import lombok.Data;

@Data
public class OcrRegionDto {
    private String field;
    private int x;
    private int y;
    private int w;
    private int h;
}
