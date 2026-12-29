package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriveAttendanceResponse {
    private Long attendanceId;
    private Long studentId;
    private String studentName;
    private String rollNumber;
    private String department;
    private String driveTitle;
    private LocalDateTime checkedInAt;
    private String scannedBy;
    private String remarks;
}