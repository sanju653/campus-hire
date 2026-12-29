package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.Job.JobStatus;
import com.smartplacement.smartplacement.entity.Job.JobType;
import com.smartplacement.smartplacement.entity.Job.WorkMode;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobResponse {

    private Long id;
    private Long companyId;
    private String companyName;
    private String companyLogoUrl;

    private Long recruiterId;
    private String recruiterName;

    private String title;
    private String description;
    private String responsibilities;
    private JobType jobType;
    private WorkMode workMode;
    private String location;
    private Double ctc;
    private Double stipend;
    private Integer vacancies;
    private LocalDateTime deadline;
    private JobStatus status;

    // Eligibility Criteria
    private Double minCgpa;
    private Double minTenthPercentage;
    private Double minTwelfthPercentage;
    private Integer maxActiveBacklogs;
    private Integer maxTotalBacklogs;
    private String eligibleDepartments;
    private Integer eligibleBatchYear;

    // Required Skills
    @Builder.Default
    private List<JobSkillDto> skills = new ArrayList<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}