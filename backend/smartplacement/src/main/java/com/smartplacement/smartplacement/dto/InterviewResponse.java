package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.Interview.InterviewStatus;
import com.smartplacement.smartplacement.entity.Interview.InterviewType;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewResponse {

    private Long id;
    private Long applicationId;
    private String studentName;
    private String studentEmail;
    private String rollNumber;

    private Long jobId;
    private String jobTitle;
    private String companyName;

    private Long roundId;
    private String roundName;

    private String interviewerName;
    private String interviewerEmail;
    private LocalDateTime scheduledAt;
    private InterviewType interviewType;
    private String meetingLink;
    private String venue;
    private InterviewStatus status;

    private InterviewFeedbackResponse feedback; // Attached if completed

    private LocalDateTime createdAt;
}