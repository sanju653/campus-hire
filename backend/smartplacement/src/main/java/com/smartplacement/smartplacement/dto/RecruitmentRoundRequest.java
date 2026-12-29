package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.RecruitmentRound.RoundType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruitmentRoundRequest {

    @NotNull(message = "Round number is required")
    private Integer roundNumber; // 1, 2, 3

    @NotBlank(message = "Round name is required")
    private String roundName; // e.g. "Technical Interview 1: DSA & Core Java"

    @NotNull(message = "Round type is required")
    private RoundType roundType; // ONLINE_ASSESSMENT, TECHNICAL_INTERVIEW, HR_INTERVIEW

    private String description;
}