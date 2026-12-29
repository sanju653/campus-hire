package com.smartplacement.smartplacement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "recruitment_rounds")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruitmentRound {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(name = "round_number", nullable = false)
    private Integer roundNumber; // 1, 2, 3...

    @Column(name = "round_name", nullable = false, length = 100)
    private String roundName; // e.g. "Technical Round 1: DSA & Core Java"

    @Enumerated(EnumType.STRING)
    @Column(name = "round_type", nullable = false, length = 40)
    private RoundType roundType;

    @Column(columnDefinition = "TEXT")
    private String description;

    public enum RoundType {
        ONLINE_ASSESSMENT,
        TECHNICAL_INTERVIEW,
        HR_INTERVIEW,
        GROUP_DISCUSSION,
        MANAGERIAL_ROUND
    }
}