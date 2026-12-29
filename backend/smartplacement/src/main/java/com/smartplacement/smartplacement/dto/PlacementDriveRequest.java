package com.smartplacement.smartplacement.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementDriveRequest {

    @NotBlank(message = "Drive title is required")
    private String title; // e.g. "Google Campus Recruitment Drive 2026"

    @NotNull(message = "Company ID is required")
    private Long companyId;

    private String description;

    @NotNull(message = "Drive date is required")
    private LocalDate driveDate;

    @NotBlank(message = "Venue is required")
    private String venue; // e.g. "Auditorium & Computing Lab 4"

    @NotNull(message = "Registration deadline is required")
    @Future(message = "Registration deadline must be a future date")
    private LocalDateTime registrationDeadline;

    private String instructions; // Dress code, resume copies, college ID required

    private Set<Long> jobIds; // List of jobs offered in this drive
}