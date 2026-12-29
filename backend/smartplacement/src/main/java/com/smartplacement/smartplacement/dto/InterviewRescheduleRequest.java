package com.smartplacement.smartplacement.dto;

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
public class InterviewRescheduleRequest {

    @NotNull(message = "New schedule time is required")
    @Future(message = "Rescheduled time must be in the future")
    private LocalDateTime scheduledAt;

    private InterviewType interviewType;

    private String meetingLink;

    private String venue;
}
