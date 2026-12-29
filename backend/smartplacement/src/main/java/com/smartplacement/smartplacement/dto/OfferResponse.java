package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.Offer.OfferStatus;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfferResponse {

    private Long id;
    private Long companyId;
    private String companyName;

    private Long studentId;
    private String studentName;
    private String rollNumber;
    private String department;

    private Long jobId;
    private String jobTitle;

    private Double ctc;
    private Double baseSalary;
    private LocalDate joiningDate;
    private LocalDateTime acceptanceDeadline;
    private String offerLetterUrl;
    private OfferStatus status;
    private LocalDateTime createdAt;
}