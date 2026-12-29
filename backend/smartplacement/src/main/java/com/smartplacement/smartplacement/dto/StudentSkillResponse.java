package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.StudentSkill.SkillProficiency;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentSkillResponse {

    private Long id;
    private Long studentId;
    private String skillName;
    private SkillProficiency proficiencyLevel;
    private LocalDateTime createdAt;
}