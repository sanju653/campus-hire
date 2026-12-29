package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeAnalysisResponse {
    private int atsScore; // 0 to 100
    private String overallSummary;
    private List<String> detectedSkills;
    private List<String> missingCriticalKeywords;
    private List<String> strengths;
    private List<String> bulletPointSuggestions;
}