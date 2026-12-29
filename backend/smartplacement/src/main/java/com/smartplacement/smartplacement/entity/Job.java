package com.smartplacement.smartplacement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Company offering the job
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    // Recruiter who created the job posting
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recruiter_id")
    private Recruiter recruiter;

    // --- Basic Job Details ---
    @Column(nullable = false, length = 150)
    private String title; // e.g. "Software Development Engineer - I"

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Column(columnDefinition = "TEXT")
    private String responsibilities;

    @Enumerated(EnumType.STRING)
    @Column(name = "job_type", nullable = false, length = 30)
    @Builder.Default
    private JobType jobType = JobType.FULL_TIME; // FULL_TIME, INTERNSHIP, PPO

    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode", nullable = false, length = 30)
    @Builder.Default
    private WorkMode workMode = WorkMode.ON_SITE; // ON_SITE, HYBRID, REMOTE

    @Column(length = 100)
    private String location; // e.g. "Bengaluru, Karnataka"

    @Column(name = "salary_ctc")
    private Double ctc; // In LPA (e.g. 18.5)

    @Column(name = "stipend_monthly")
    private Double stipend; // For internships (e.g. 45000.0)

    @Column(name = "vacancies")
    private Integer vacancies;

    @Column(name = "application_deadline", nullable = false)
    private LocalDateTime deadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private JobStatus status = JobStatus.DRAFT; // DRAFT, PUBLISHED, CLOSED, ARCHIVED

    // --- Smart Eligibility Criteria (Used by Eligibility Engine) ---
    @Column(name = "min_cgpa")
    @Builder.Default
    private Double minCgpa = 0.0;

    @Column(name = "min_tenth_percentage")
    @Builder.Default
    private Double minTenthPercentage = 0.0;

    @Column(name = "min_twelfth_percentage")
    @Builder.Default
    private Double minTwelfthPercentage = 0.0;

    @Column(name = "max_active_backlogs")
    @Builder.Default
    private Integer maxActiveBacklogs = 0; // 0 means strict zero backlog policy

    @Column(name = "max_total_backlogs")
    @Builder.Default
    private Integer maxTotalBacklogs = 0; // Backlog history limit

    // Comma-separated list of allowed departments (e.g. "Computer Science and Engineering,Information Technology")
    @Column(name = "eligible_departments", length = 500)
    private String eligibleDepartments;

    // Target graduation batch year (e.g. 2026)
    @Column(name = "eligible_batch_year")
    private Integer eligibleBatchYear;

    // --- Required Skills ---
    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<JobSkill> requiredSkills = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum JobType {
        FULL_TIME,
        INTERNSHIP,
        PPO
    }

    public enum WorkMode {
        ON_SITE,
        HYBRID,
        REMOTE
    }

    public enum JobStatus {
        DRAFT,
        PUBLISHED,
        CLOSED,
        ARCHIVED
    }
}