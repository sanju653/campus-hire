package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.JobApplication.ApplicationStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatusHistoryResponse {
    private Long id;
    private ApplicationStatus previousStatus;
    private ApplicationStatus newStatus;
    private String comment;
    private LocalDateTime changedAt;
}