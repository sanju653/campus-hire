package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.Job.JobType;
import com.smartplacement.smartplacement.entity.Job.WorkMode;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobRequest {

    @NotNull(message = "Company ID is required")
    private Long companyId;

    private Long recruiterId;

    @NotBlank(message = "Job title is required")
    private String title;

    @NotBlank(message = "Job description is required")
    private String description;

    private String responsibilities;

    @NotNull(message = "Job type is required (FULL_TIME, INTERNSHIP, PPO)")
    private JobType jobType;

    private WorkMode workMode;

    private String location;

    private Double ctc; // In LPA (e.g. 14.5)

    private Double stipend; // For internships

    private Integer vacancies;

    @NotNull(message = "Application deadline is required")
    @Future(message = "Deadline must be a future date")
    private LocalDateTime deadline;

    // --- Eligibility Criteria ---
    private Double minCgpa;

    private Double minTenthPercentage;

    private Double minTwelfthPercentage;

    private Integer maxActiveBacklogs;

    private Integer maxTotalBacklogs;

    private String eligibleDepartments; // e.g. "Computer Science and Engineering,Information Technology"

    private Integer eligibleBatchYear; // e.g. 2026

    // --- Skills ---
    @Builder.Default
    private List<JobSkillDto> skills = new ArrayList<>();
}