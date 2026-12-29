package com.smartplacement.smartplacement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DriveCheckInRequest {

    @NotBlank(message = "Ticket QR token is required")
    private String ticketToken; // The scanned payload from student's pass

    private String scannedBy; // e.g. "Volunteer Team / TPO"

    private String remarks; // e.g. "Verified physical ID"
}