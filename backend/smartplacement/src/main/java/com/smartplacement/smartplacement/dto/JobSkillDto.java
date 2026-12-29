package com.smartplacement.smartplacement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobSkillDto {

    @NotBlank(message = "Skill name is required")
    private String skillName; // e.g. "Java", "Spring Boot", "MySQL"

    @Builder.Default
    private Boolean isRequired = true; // true = Mandatory, false = Preferred
}