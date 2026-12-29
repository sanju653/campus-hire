package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProjectResponse {

    private Long id;
    private Long studentId;
    private String title;
    private String description;
    private String techStack;
    private String githubUrl;
    private String liveUrl;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isOngoing;
    private LocalDateTime createdAt;
}