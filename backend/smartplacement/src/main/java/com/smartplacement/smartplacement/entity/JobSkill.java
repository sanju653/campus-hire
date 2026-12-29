package com.smartplacement.smartplacement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "job_skills")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_id", nullable = false)
    private Job job;

    @Column(name = "skill_name", nullable = false, length = 80)
    private String skillName; // e.g. "Java", "Spring Boot", "MySQL", "AWS"

    @Column(name = "is_required", nullable = false)
    @Builder.Default
    private Boolean isRequired = true; // true = Mandatory, false = Good to have / Preferred
}