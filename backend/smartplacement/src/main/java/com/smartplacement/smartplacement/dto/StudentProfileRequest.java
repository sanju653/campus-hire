package com.smartplacement.smartplacement.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentProfileRequest {

    @NotBlank(message = "Roll number is required")
    private String rollNumber;

    private String registrationNumber;

    private LocalDate dateOfBirth;

    private String gender;

    private String bio;

    @NotNull(message = "User ID is required")
    private Long userId;

    // Academic Information
    @NotBlank(message = "College name is required")
    private String collegeName;

    @NotBlank(message = "Department/Branch is required")
    private String department;

    @NotBlank(message = "Degree is required")
    private String degree;

    @NotNull(message = "Graduation year is required")
    @Min(value = 2020, message = "Graduation year must be valid")
    private Integer graduationYear;

    @Min(value = 1, message = "Current semester must be between 1 and 8")
    @Max(value = 8, message = "Current semester must be between 1 and 8")
    private Integer currentSemester;

    @DecimalMin(value = "0.0", message = "CGPA cannot be negative")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10.0")
    private Double cgpa;

    @DecimalMin(value = "0.0", message = "10th percentage must be positive")
    @DecimalMax(value = "100.0", message = "10th percentage cannot exceed 100")
    private Double tenthPercentage;

    @DecimalMin(value = "0.0", message = "12th percentage must be positive")
    @DecimalMax(value = "100.0", message = "12th percentage cannot exceed 100")
    private Double twelfthPercentage;

    private Double diplomaPercentage;

    @Min(value = 0, message = "Active backlogs cannot be negative")
    private Integer activeBacklogs;

    @Min(value = 0, message = "Total backlogs cannot be negative")
    private Integer totalBacklogs;
}