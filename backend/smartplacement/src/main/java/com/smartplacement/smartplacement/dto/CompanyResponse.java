package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.Company.VerificationStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyResponse {

    private Long id;
    private String name;
    private String industry;
    private String description;
    private String website;
    private String logoUrl;
    private String location;
    private VerificationStatus verificationStatus;
    private LocalDateTime createdAt;
}