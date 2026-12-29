package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.JobApplication.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationStatusUpdateRequest {

    @NotNull(message = "New status is required")
    private ApplicationStatus status; // SHORTLISTED, INTERVIEW_SCHEDULED, REJECTED, SELECTED

    private String comment; // e.g. "Cleared technical round 1"

    private String recruiterNotes; // Internal notes
}