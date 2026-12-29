package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentFullProfileResponse {

    // Identity & Account
    private Long id;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    // Personal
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

    // Sub-sections
    @Builder.Default
    private List<StudentSkillResponse> skills = new ArrayList<>();

    @Builder.Default
    private List<StudentProjectResponse> projects = new ArrayList<>();

    @Builder.Default
    private List<StudentExperienceResponse> experiences = new ArrayList<>();

    @Builder.Default
    private List<StudentCertificationResponse> certifications = new ArrayList<>();

    @Builder.Default
    private List<StudentSocialLinkResponse> socialLinks = new ArrayList<>();

    @Builder.Default
    private List<StudentResumeResponse> resumes = new ArrayList<>();

    private StudentResumeResponse defaultResume;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}