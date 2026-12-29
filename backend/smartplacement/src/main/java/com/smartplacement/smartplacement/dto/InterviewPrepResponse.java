package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InterviewPrepResponse {

    private Long jobId;
    private String jobTitle;
    private String companyName;

    @Builder.Default
    private List<InterviewQuestion> technicalQuestions = new ArrayList<>();

    @Builder.Default
    private List<InterviewQuestion> behavioralQuestions = new ArrayList<>();

    @Builder.Default
    private List<InterviewQuestion> scenarioQuestions = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InterviewQuestion {
        private String question;
        private String category; // e.g. "Core Java", "System Design", "Leadership"
        private String difficulty; // "EASY", "MEDIUM", "HARD"
        private String idealAnswerPoints;
    }
}