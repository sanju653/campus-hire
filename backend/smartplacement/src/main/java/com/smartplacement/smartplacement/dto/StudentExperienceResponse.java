package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentExperienceResponse {

    private Long id;
    private Long studentId;
    private String companyName;
    private String roleTitle;
    private String location;
    private String employmentType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isCurrent;
    private String description;
    private LocalDateTime createdAt;
}