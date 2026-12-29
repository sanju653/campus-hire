package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.*;
import com.smartplacement.smartplacement.service.InterviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class InterviewController {

    private final InterviewService interviewService;

    // 1. Add Recruitment Round to a Job
    @PostMapping("/jobs/{jobId}/rounds")
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<RecruitmentRoundResponse>> addRoundToJob(
            @PathVariable Long jobId,
            @Valid @RequestBody RecruitmentRoundRequest request) {
        RecruitmentRoundResponse response = interviewService.addRoundToJob(jobId, request);
        return new ResponseEntity<>(
                ApiResponse.success("Recruitment round added successfully", response),
                HttpStatus.CREATED
        );
    }

    // 2. Get All Rounds for a Job
    @GetMapping("/jobs/{jobId}/rounds")
    public ResponseEntity<ApiResponse<List<RecruitmentRoundResponse>>> getRoundsByJob(
            @PathVariable Long jobId) {
        List<RecruitmentRoundResponse> rounds = interviewService.getRoundsByJob(jobId);
        return ResponseEntity.ok(ApiResponse.success("Job rounds retrieved", rounds));
    }

    // 3. Schedule Interview
    @PostMapping("/interviews/schedule")
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<InterviewResponse>> scheduleInterview(
            @Valid @RequestBody InterviewScheduleRequest request) {
        InterviewResponse response = interviewService.scheduleInterview(request);
        return new ResponseEntity<>(
                ApiResponse.success("Interview scheduled successfully", response),
                HttpStatus.CREATED
        );
    }

    // 4. Get Student's Scheduled Interviews (Student Calendar)
    @GetMapping("/interviews/student/{studentId}")
    public ResponseEntity<ApiResponse<List<InterviewResponse>>> getInterviewsByStudent(
            @PathVariable Long studentId) {
        List<InterviewResponse> interviews = interviewService.getInterviewsByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Student interviews retrieved", interviews));
    }

    // 5. Submit Interviewer Feedback
    @PostMapping("/interviews/{interviewId}/feedback")
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<InterviewResponse>> submitFeedback(
            @PathVariable Long interviewId,
            @Valid @RequestBody InterviewFeedbackRequest request) {
        InterviewResponse response = interviewService.submitFeedback(interviewId, request);
        return ResponseEntity.ok(ApiResponse.success("Interview feedback submitted successfully", response));
    }

    // 6. Get All Interviews Scheduled for a Job (Recruiter / TPO)
    @GetMapping("/interviews/job/{jobId}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<InterviewResponse>>> getInterviewsByJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Job interviews retrieved", interviewService.getInterviewsByJob(jobId)));
    }

    // 7. Reschedule Interview (FR-78)
    @PatchMapping("/interviews/{interviewId}/reschedule")
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<InterviewResponse>> rescheduleInterview(
            @PathVariable Long interviewId,
            @Valid @RequestBody InterviewRescheduleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Interview rescheduled successfully", interviewService.rescheduleInterview(interviewId, request)));
    }
}