package com.smartplacement.smartplacement.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkillGapResponse {
    private String targetRole;
    private int matchPercentage;
    private List<String> acquiredSkills;
    private List<String> missingSkills;
    private List<WeeklyRoadmap> roadmap;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class WeeklyRoadmap {
        private String week; // e.g. "Week 1: Advanced Concurrency & Collections"
        private String goal;
        private List<String> topicsToLearn;
        private List<String> recommendedProjects;
    }
}