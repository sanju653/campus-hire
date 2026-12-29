package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfileResponse {

    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    private Long id;
    private String rollNumber;
    private String registrationNumber;
    private LocalDate dateOfBirth;
    private String gender;
    private String bio;

    // Academic Details
    private String collegeName;
    private String department;
    private String degree;
    private Integer graduationYear;
    private Integer currentSemester;
    private Double cgpa;
    private Double tenthPercentage;
    private Double twelfthPercentage;
    private Double diplomaPercentage;

    // Backlogs & Status
    private Integer activeBacklogs;
    private Integer totalBacklogs;
    private Boolean isPlaced;
    private Integer profileCompletionPercentage;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}