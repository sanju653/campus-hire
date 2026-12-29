package com.smartplacement.smartplacement.dto;

import com.smartplacement.smartplacement.entity.InterviewFeedback.Recommendation;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewFeedbackRequest {

    @Min(value = 1, message = "Technical score must be between 1 and 10")
    @Max(value = 10, message = "Technical score must be between 1 and 10")
    private Integer technicalScore;

    @Min(value = 1, message = "Communication score must be between 1 and 10")
    @Max(value = 10, message = "Communication score must be between 1 and 10")
    private Integer communicationScore;

    @NotNull(message = "Overall rating is required")
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    private Integer overallRating; // 1 to 5 stars

    @NotNull(message = "Hiring recommendation is required")
    private Recommendation recommendation; // STRONG_HIRE, HIRE, LEAN_REJECT, REJECT

    private String feedbackComments;
}