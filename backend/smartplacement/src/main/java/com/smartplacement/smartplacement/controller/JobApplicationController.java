package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.*;
import com.smartplacement.smartplacement.service.JobApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/applications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    // 1. Student applies for a job
    @PostMapping("/apply")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> applyForJob(
            @Valid @RequestBody JobApplicationRequest request) {
        JobApplicationResponse response = applicationService.applyForJob(request);
        return new ResponseEntity<>(
                ApiResponse.success("Application submitted successfully!", response),
                HttpStatus.CREATED
        );
    }

    // 2. Student views their applications
    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<JobApplicationResponse>>> getStudentApplications(
            @PathVariable Long studentId) {
        List<JobApplicationResponse> applications = applicationService.getApplicationsByStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Applications retrieved successfully", applications));
    }

    // 3. Recruiter views all applicants for a job
    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<JobApplicationResponse>>> getJobApplicants(
            @PathVariable Long jobId) {
        List<JobApplicationResponse> applicants = applicationService.getApplicantsByJob(jobId);
        return ResponseEntity.ok(ApiResponse.success("Job applicants retrieved successfully", applicants));
    }

    // 4. Recruiter updates candidate status (e.g. SHORTLISTED, REJECTED)
    @PatchMapping("/{applicationId}/status")
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> updateStatus(
            @PathVariable Long applicationId,
            @Valid @RequestBody ApplicationStatusUpdateRequest request) {
        JobApplicationResponse response = applicationService.updateStatus(applicationId, request);
        return ResponseEntity.ok(ApiResponse.success("Application status updated", response));
    }

    // 5. View status audit history
    @GetMapping("/{applicationId}/history")
    public ResponseEntity<ApiResponse<List<StatusHistoryResponse>>> getStatusHistory(
            @PathVariable Long applicationId) {
        List<StatusHistoryResponse> history = applicationService.getApplicationHistory(applicationId);
        return ResponseEntity.ok(ApiResponse.success("Status history retrieved", history));
    }

    // 6. Student withdraws application (FR-48)
    @PatchMapping("/{applicationId}/withdraw")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<JobApplicationResponse>> withdrawApplication(
            @PathVariable Long applicationId,
            @RequestParam Long studentId) {
        JobApplicationResponse response = applicationService.withdrawApplication(applicationId, studentId);
        return ResponseEntity.ok(ApiResponse.success("Application withdrawn successfully", response));
    }

    // 7. Recruiter bulk updates applicant statuses (FR-68)
    @PatchMapping("/bulk-status")
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<List<JobApplicationResponse>>> bulkUpdateStatus(
            @Valid @RequestBody BulkStatusUpdateRequest request) {
        List<JobApplicationResponse> updated = applicationService.bulkUpdateStatus(request);
        return ResponseEntity.ok(ApiResponse.success("Bulk status update completed", updated));
    }
}