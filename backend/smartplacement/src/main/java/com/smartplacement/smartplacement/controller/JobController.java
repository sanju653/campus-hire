package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.EligibilityCheckResponse;
import com.smartplacement.smartplacement.dto.JobRecommendationResponse;
import com.smartplacement.smartplacement.dto.JobRequest;
import com.smartplacement.smartplacement.dto.JobResponse;
import com.smartplacement.smartplacement.entity.Job.JobStatus;
import com.smartplacement.smartplacement.service.EligibilityService;
import com.smartplacement.smartplacement.service.JobService;
import com.smartplacement.smartplacement.service.RecommendationService;
import com.smartplacement.smartplacement.service.SavedJobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class JobController {

    private final JobService jobService;
    private final EligibilityService eligibilityService; // Add to constructor/Lombok
    private final RecommendationService recommendationService;
    private final SavedJobService savedJobService;

    // 1. Create a Job Posting
    @PostMapping
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<JobResponse>> createJob(
            @Valid @RequestBody JobRequest request) {
        JobResponse response = jobService.createJob(request);
        return new ResponseEntity<>(
                ApiResponse.success("Job posted successfully", response),
                HttpStatus.CREATED
        );
    }

    // 2. Get Job Details by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JobResponse>> getJobById(@PathVariable Long id) {
        JobResponse response = jobService.getJobById(id);
        return ResponseEntity.ok(ApiResponse.success("Job details retrieved", response));
    }

    // 3. Active Published Jobs Feed (For Students)
    @GetMapping("/published")
    public ResponseEntity<ApiResponse<List<JobResponse>>> getPublishedJobs() {
        List<JobResponse> jobs = jobService.getPublishedActiveJobs();
        return ResponseEntity.ok(ApiResponse.success("Active jobs retrieved", jobs));
    }

    // 4. Jobs of a specific company (For Recruiter)
    @GetMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<List<JobResponse>>> getJobsByCompany(@PathVariable Long companyId) {
        List<JobResponse> jobs = jobService.getJobsByCompany(companyId);
        return ResponseEntity.ok(ApiResponse.success("Company jobs retrieved", jobs));
    }

    // 5. All jobs (For TPO / Admin)
    @GetMapping
    public ResponseEntity<ApiResponse<List<JobResponse>>> getAllJobs() {
        List<JobResponse> jobs = jobService.getAllJobs();
        return ResponseEntity.ok(ApiResponse.success("All jobs retrieved", jobs));
    }

    // 6. Update Job Status (e.g. CLOSE or PUBLISH)
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<JobResponse>> updateJobStatus(
            @PathVariable Long id,
            @RequestParam JobStatus status) {
        JobResponse response = jobService.updateJobStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Job status updated to " + status, response));
    }
    // 7. Check Student Eligibility for a Job (FR-38 to FR-41)
    @GetMapping("/{jobId}/eligibility/{studentId}")
    public ResponseEntity<ApiResponse<EligibilityCheckResponse>> checkEligibility(
            @PathVariable Long jobId,
            @PathVariable Long studentId) {
        EligibilityCheckResponse response = eligibilityService.checkEligibility(studentId, jobId);
        return ResponseEntity.ok(ApiResponse.success("Eligibility evaluated", response));
    }

    // 8. Smart Job Recommendations & Match Score (FR-104 to FR-107)
    @GetMapping("/recommendations/{studentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<JobRecommendationResponse>>> getJobRecommendations(
            @PathVariable Long studentId) {
        List<JobRecommendationResponse> recommendations = recommendationService.getRecommendationsForStudent(studentId);
        return ResponseEntity.ok(ApiResponse.success("Job recommendations calculated", recommendations));
    }

    // 9. Update Job Details (FR-32)
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'TPO_ADMIN', 'ADMIN')")
    public ResponseEntity<ApiResponse<JobResponse>> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobRequest request) {
        JobResponse response = jobService.updateJob(id, request);
        return ResponseEntity.ok(ApiResponse.success("Job updated successfully", response));
    }

    // 10. Toggle Job Bookmark (FR-36)
    @PostMapping("/{jobId}/bookmark/{studentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<Boolean>> toggleBookmark(
            @PathVariable Long jobId,
            @PathVariable Long studentId) {
        boolean bookmarked = savedJobService.toggleBookmark(studentId, jobId);
        return ResponseEntity.ok(ApiResponse.success(
                bookmarked ? "Job bookmarked" : "Bookmark removed", bookmarked));
    }

    // 11. Get Student's Bookmarked Job IDs (FR-36)
    @GetMapping("/bookmarks/{studentId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<List<Long>>> getBookmarkedJobIds(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.success(
                "Bookmarked jobs retrieved", savedJobService.getBookmarkedJobIds(studentId)));
    }
}