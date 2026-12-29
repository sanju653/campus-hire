package com.smartplacement.smartplacement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "interviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private JobApplication application;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "round_id", nullable = false)
    private RecruitmentRound round;

    @Column(name = "interviewer_name", length = 100)
    private String interviewerName; // e.g. "Siddharth Verma (Senior Staff Engineer)"

    @Column(name = "interviewer_email", length = 120)
    private String interviewerEmail;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "interview_type", nullable = false, length = 30)
    @Builder.Default
    private InterviewType interviewType = InterviewType.ONLINE;

    @Column(name = "meeting_link", length = 500)
    private String meetingLink; // e.g. Google Meet or Microsoft Teams link

    @Column(length = 150)
    private String venue; // For in-person interviews (e.g. "Main Block - Seminar Hall 2")

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private InterviewStatus status = InterviewStatus.SCHEDULED;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum InterviewType {
        ONLINE,
        IN_PERSON
    }

    public enum InterviewStatus {
        SCHEDULED,
        COMPLETED,
        RESCHEDULED,
        CANCELLED
    }
}