package com.smartplacement.smartplacement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "interview_feedback")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interview_id", referencedColumnName = "id", nullable = false, unique = true)
    private Interview interview;

    @Column(name = "technical_score")
    private Integer technicalScore; // 1 to 10

    @Column(name = "communication_score")
    private Integer communicationScore; // 1 to 10

    @Column(name = "overall_rating", nullable = false)
    private Integer overallRating; // 1 to 5 stars

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Recommendation recommendation;

    @Column(columnDefinition = "TEXT")
    private String feedbackComments; // Detailed feedback on strengths and areas of improvement

    @CreationTimestamp
    @Column(name = "submitted_at", updatable = false)
    private LocalDateTime submittedAt;

    public enum Recommendation {
        STRONG_HIRE,
        HIRE,
        LEAN_HIRE,
        LEAN_REJECT,
        REJECT
    }
}