package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.JobApplication.ApplicationStatus;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BulkStatusUpdateRequest {

    @NotEmpty(message = "At least one application ID is required")
    private List<Long> applicationIds;

    @NotNull(message = "Target status is required")
    private ApplicationStatus status;

    private String comment;
}
