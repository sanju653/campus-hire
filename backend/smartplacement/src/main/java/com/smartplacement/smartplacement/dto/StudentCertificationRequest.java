package com.smartplacement.smartplacement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentCertificationRequest {

    @NotBlank(message = "Certificate name is required")
    private String certificateName; // e.g. "AWS Certified Solutions Architect"

    @NotBlank(message = "Issuing organization is required")
    private String issuingOrganization; // e.g. "Amazon Web Services"

    private LocalDate issueDate;

    private LocalDate expirationDate;

    private String credentialId;

    private String credentialUrl;
}