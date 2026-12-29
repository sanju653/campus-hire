package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.JobApplication.ApplicationStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplicationResponse {

    private Long id;

    // Student info
    private Long studentId;
    private String studentName;
    private String rollNumber;
    private String department;
    private Double cgpa;
    private Integer activeBacklogs;

    // Job & Company info
    private Long jobId;
    private String jobTitle;
    private Long companyId;
    private String companyName;
    private Double ctc;

    // Resume info
    private Long resumeId;
    private String resumeTitle;
    private String resumeUrl;

    // Application details
    private ApplicationStatus status;
    private String recruiterNotes;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
}