package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.InterviewPrepResponse;
import com.smartplacement.smartplacement.dto.ResumeAnalysisResponse;
import com.smartplacement.smartplacement.dto.SkillGapResponse;
import com.smartplacement.smartplacement.service.AiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AiController {

    private final AiService aiService;

    // 1. Gemini ATS Resume Analyzer (FR-99 to FR-103)
    @PostMapping("/resume-analysis/{studentId}/{jobId}")
    public ResponseEntity<ApiResponse<ResumeAnalysisResponse>> analyzeResume(
            @PathVariable Long studentId,
            @PathVariable Long jobId) {
        ResumeAnalysisResponse response = aiService.analyzeResumeForJob(studentId, jobId);
        return ResponseEntity.ok(ApiResponse.success("Gemini ATS resume analysis completed successfully", response));
    }

    // 2. Gemini Skill-Gap Analyzer & Roadmap (FR-109 to FR-113)
    @PostMapping("/skill-gap/{studentId}")
    public ResponseEntity<ApiResponse<SkillGapResponse>> analyzeSkillGap(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "Full Stack Java Developer") String targetRole) {
        SkillGapResponse response = aiService.generateSkillGapAndRoadmap(studentId, targetRole);
        return ResponseEntity.ok(ApiResponse.success("Skill gap analysis & learning roadmap generated", response));
    }

    // 3. AI Mock Interview Question Generator (FR-130)
    @PostMapping("/generate-questions/{jobId}")
    public ResponseEntity<ApiResponse<InterviewPrepResponse>> generateInterviewQuestions(
            @PathVariable Long jobId) {
        InterviewPrepResponse response = aiService.generateInterviewQuestions(jobId);
        return ResponseEntity.ok(ApiResponse.success("AI interview questions generated successfully", response));
    }
}