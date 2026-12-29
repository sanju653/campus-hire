package com.smartplacement.smartplacement.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfferRequest {

    @NotNull(message = "Company ID is required")
    private Long companyId;

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Job ID is required")
    private Long jobId;

    @NotNull(message = "CTC package is required")
    @Positive(message = "CTC must be positive")
    private Double ctc; // In LPA (e.g. 18.5)

    private Double baseSalary;

    private LocalDate joiningDate;

    @NotNull(message = "Acceptance deadline is required")
    @Future(message = "Deadline must be a future date")
    private LocalDateTime acceptanceDeadline;

    private String offerLetterUrl; // Link to uploaded PDF
}