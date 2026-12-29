package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.InterviewFeedback.Recommendation;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewFeedbackResponse {
    private Long id;
    private Long interviewId;
    private Integer technicalScore;
    private Integer communicationScore;
    private Integer overallRating;
    private Recommendation recommendation;
    private String feedbackComments;
    private LocalDateTime submittedAt;
}