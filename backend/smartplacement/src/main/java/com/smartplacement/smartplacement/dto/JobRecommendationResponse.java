package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobRecommendationResponse {

    private Long jobId;
    private String jobTitle;
    private String companyName;
    private String location;
    private String workMode;
    private Double ctc;
    private LocalDateTime deadline;

    private int matchScore; // 0 to 100
    private boolean eligible;

    @Builder.Default
    private List<String> matchedSkills = new ArrayList<>();

    @Builder.Default
    private List<String> missingSkills = new ArrayList<>();
}
