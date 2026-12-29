package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.RecruiterRequest;
import com.smartplacement.smartplacement.dto.RecruiterResponse;
import com.smartplacement.smartplacement.service.RecruiterService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/recruiters")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RecruiterController {

    private final RecruiterService recruiterService;

    // 1. Onboard / Create Recruiter profile
    @PostMapping
    public ResponseEntity<ApiResponse<RecruiterResponse>> onboardRecruiter(
            @Valid @RequestBody RecruiterRequest request) {
        RecruiterResponse response = recruiterService.onboardRecruiter(request);
        return new ResponseEntity<>(
                ApiResponse.success("Recruiter onboarded successfully", response),
                HttpStatus.CREATED
        );
    }

    // 2. Get recruiter by ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RecruiterResponse>> getRecruiterById(@PathVariable Long id) {
        RecruiterResponse response = recruiterService.getRecruiterById(id);
        return ResponseEntity.ok(ApiResponse.success("Recruiter retrieved successfully", response));
    }

    // 3. Get recruiter by User ID (Useful after login)
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<RecruiterResponse>> getRecruiterByUserId(@PathVariable Long userId) {
        RecruiterResponse response = recruiterService.getRecruiterByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Recruiter profile retrieved", response));
    }

    // 4. List all recruiters of a company
    @GetMapping("/company/{companyId}")
    public ResponseEntity<ApiResponse<List<RecruiterResponse>>> getRecruitersByCompany(@PathVariable Long companyId) {
        List<RecruiterResponse> recruiters = recruiterService.getRecruitersByCompany(companyId);
        return ResponseEntity.ok(ApiResponse.success("Company recruiters retrieved", recruiters));
    }
}