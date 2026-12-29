package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EligibilityCheckResponse {

    private Long studentId;
    private Long jobId;
    private String jobTitle;
    private String companyName;

    private boolean isEligible;

    // List of passed and failed criterion with explanations
    @Builder.Default
    private List<CriterionResult> criteria = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CriterionResult {
        private String criterionName; // e.g. "Minimum CGPA", "Active Backlogs", "Department"
        private String requirement;   // e.g. ">= 7.50"
        private String actualValue;   // e.g. "8.85"
        private boolean passed;
        private String message;       // e.g. "Passed: CGPA satisfies requirement"
    }
}