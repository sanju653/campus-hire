package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.StudentSkill.SkillProficiency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentSkillRequest {

    @NotBlank(message = "Skill name is required")
    private String skillName; // e.g. "Java", "Spring Boot", "React"

    @NotNull(message = "Proficiency level is required")
    private SkillProficiency proficiencyLevel; // BEGINNER, INTERMEDIATE, ADVANCED
}