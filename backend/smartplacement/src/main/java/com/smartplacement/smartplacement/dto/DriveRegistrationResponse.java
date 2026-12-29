package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriveRegistrationResponse {

    private Long registrationId;
    private Long driveId;
    private String driveTitle;
    private String companyName;
    private LocalDate driveDate;
    private String venue;
    private String instructions;

    // Student Info
    private Long studentId;
    private String studentName;
    private String rollNumber;
    private String department;

    // Digital Admit Pass QR Token
    private String ticketToken; // Unique UUID
    private String qrCodeBase64; // Ready to render in React: <img src={qrCodeBase64} />

    private LocalDateTime registeredAt;
}