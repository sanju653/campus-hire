package com.smartplacement.smartplacement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProjectRequest {

    @NotBlank(message = "Project title is required")
    private String title;

    private String description;

    private String techStack; // e.g. "Java, Spring Boot, MySQL, React"

    private String githubUrl;

    private String liveUrl;

    private LocalDate startDate;

    private LocalDate endDate;

    @Builder.Default
    private Boolean isOngoing = false;
}