package com.example.demo_library_management.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EvaluateSummaryDTO {
    private Long idBook;
    private double average;
    private long total;
}
