package com.smartplacement.smartplacement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyRequest {

    @NotBlank(message = "Company name is required")
    private String name; // e.g. "Google", "Microsoft"

    private String industry; // e.g. "Information Technology", "Fintech"

    private String description;

    private String website;

    private String logoUrl;

    private String location;
}