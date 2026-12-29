package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.Interview.InterviewStatus;
import com.smartplacement.smartplacement.entity.Interview.InterviewType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewScheduleRequest {

    @NotNull(message = "Application ID is required")
    private Long applicationId;

    @NotNull(message = "Round ID is required")
    private Long roundId;

    private String interviewerName; // e.g. "Siddharth Verma"

    private String interviewerEmail;

    @NotNull(message = "Schedule time is required")
    @Future(message = "Interview must be scheduled for a future time")
    private LocalDateTime scheduledAt;

    @NotNull(message = "Interview type is required (ONLINE or IN_PERSON)")
    private InterviewType interviewType;

    private String meetingLink; // e.g. "https://meet.google.com/abc-defg-hij"

    private String venue; // e.g. "Campus Lab 3 - Placement Cell"
}