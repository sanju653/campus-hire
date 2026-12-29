package com.smartplacement.smartplacement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "placement_drives")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementDrive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title; // e.g. "Google Campus Recruitment Drive 2026"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "drive_date", nullable = false)
    private LocalDate driveDate;

    @Column(nullable = false, length = 150)
    private String venue; // e.g. "Main Auditorium & Computing Lab 4"

    @Column(name = "registration_deadline", nullable = false)
    private LocalDateTime registrationDeadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private DriveStatus status = DriveStatus.REGISTRATION_OPEN;

    @Column(columnDefinition = "TEXT")
    private String instructions; // Dress code, documents required (admit card, resume, ID)

    // A single placement drive can offer multiple job profiles (e.g. SDE-1, Cloud Engineer)
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "drive_jobs",
            joinColumns = @JoinColumn(name = "drive_id"),
            inverseJoinColumns = @JoinColumn(name = "job_id")
    )
    @Builder.Default
    private Set<Job> jobs = new HashSet<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum DriveStatus {
        UPCOMING,
        REGISTRATION_OPEN,
        REGISTRATION_CLOSED,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }
}