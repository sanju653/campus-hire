package com.smartplacement.smartplacement.entity;



import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Links to the authentication user record
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false, unique = true)
    private User user;

    // --- Identification ---
    @Column(name = "roll_number", unique = true, nullable = false, length = 50)
    private String rollNumber;

    @Column(name = "registration_number", unique = true, length = 50)
    private String registrationNumber;

    // --- Personal Information ---
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(length = 20)
    private String gender; // MALE, FEMALE, OTHER

    @Column(columnDefinition = "TEXT")
    private String bio;

    // --- Academic Details (Used by Smart Eligibility Engine) ---
    @Column(nullable = false, length = 100)
    private String collegeName;

    @Column(nullable = false, length = 100)
    private String department; // e.g., "Computer Science", "Information Technology"

    @Column(nullable = false, length = 50)
    private String degree; // e.g., "B.Tech", "MCA", "M.Tech"

    @Column(name = "graduation_year", nullable = false)
    private Integer graduationYear; // e.g., 2026

    @Column(name = "current_semester")
    private Integer currentSemester;

    @Column(name = "cgpa")
    private Double cgpa; // e.g., 8.75

    @Column(name = "tenth_percentage")
    private Double tenthPercentage;

    @Column(name = "twelfth_percentage")
    private Double twelfthPercentage;

    @Column(name = "diploma_percentage")
    private Double diplomaPercentage;

    // --- Backlogs (Strict eligibility requirement) ---
    @Column(name = "active_backlogs", nullable = false)
    @Builder.Default
    private Integer activeBacklogs = 0;

    @Column(name = "total_backlogs", nullable = false)
    @Builder.Default
    private Integer totalBacklogs = 0;

    // --- Placement & Profile Status ---
    @Column(name = "is_placed", nullable = false)
    @Builder.Default
    private Boolean isPlaced = false;

    @Column(name = "profile_completion_percentage", nullable = false)
    @Builder.Default
    private Integer profileCompletionPercentage = 0;

    // --- Timestamps ---
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Place inside StudentRepository.java:
    //orphanRemoval = true in JPA
    //It means when a child entity is removed from its parent relationship, JPA automatically deletes that child from the database.

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudentSkill> skills = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudentProject> projects = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudentExperience> experiences = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudentCertification> certifications = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudentSocialLink> socialLinks = new ArrayList<>();

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StudentResume> studentresumes = new ArrayList<>();
}