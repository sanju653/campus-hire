package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.PlacementDrive.DriveStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementDriveResponse {

    private Long id;
    private String title;
    private Long companyId;
    private String companyName;
    private String companyLogoUrl;
    private String description;
    private LocalDate driveDate;
    private String venue;
    private LocalDateTime registrationDeadline;
    private DriveStatus status;
    private String instructions;

    @Builder.Default
    private List<JobResponse> jobs = new ArrayList<>();

    private long registeredCount;
    private long attendedCount;

    private LocalDateTime createdAt;
}