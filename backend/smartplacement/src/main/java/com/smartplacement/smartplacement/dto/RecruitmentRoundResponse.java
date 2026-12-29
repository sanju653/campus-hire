package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.RecruitmentRound.RoundType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruitmentRoundResponse {
    private Long id;
    private Long jobId;
    private Integer roundNumber;
    private String roundName;
    private RoundType roundType;
    private String description;
}