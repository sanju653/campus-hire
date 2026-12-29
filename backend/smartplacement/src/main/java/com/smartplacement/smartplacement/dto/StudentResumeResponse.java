package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResumeResponse {

    private Long id;
    private Long studentId;
    private String resumeTitle;
    private String fileName;
    private String fileUrl;
    private Long fileSize; // In bytes
    private Boolean isDefault;
    private LocalDateTime createdAt;
}