package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.StudentExperienceRequest;
import com.smartplacement.smartplacement.dto.StudentExperienceResponse;
import com.smartplacement.smartplacement.service.StudentExperienceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students/{studentId}/experiences")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentExperienceController {

    private final StudentExperienceService experienceService;

    // 1. Add Experience
    @PostMapping
    public ResponseEntity<ApiResponse<StudentExperienceResponse>> addExperience(
            @PathVariable Long studentId,
            @Valid @RequestBody StudentExperienceRequest request) {
        StudentExperienceResponse response = experienceService.addExperience(studentId, request);
        return new ResponseEntity<>(
                ApiResponse.success("Experience added successfully", response),
                HttpStatus.CREATED
        );
    }

    // 2. Get All Experiences for a Student
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentExperienceResponse>>> getExperiences(@PathVariable Long studentId) {
        List<StudentExperienceResponse> experiences = experienceService.getExperiencesByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success("Experiences retrieved successfully", experiences));
    }

    // 3. Update Experience
    @PutMapping("/{experienceId}")
    public ResponseEntity<ApiResponse<StudentExperienceResponse>> updateExperience(
            @PathVariable Long studentId,
            @PathVariable Long experienceId,
            @Valid @RequestBody StudentExperienceRequest request) {
        StudentExperienceResponse response = experienceService.updateExperience(studentId, experienceId, request);
        return ResponseEntity.ok(ApiResponse.success("Experience updated successfully", response));
    }

    // 4. Delete Experience
    @DeleteMapping("/{experienceId}")
    public ResponseEntity<ApiResponse<Void>> deleteExperience(
            @PathVariable Long studentId,
            @PathVariable Long experienceId) {
        experienceService.deleteExperience(studentId, experienceId);
        return ResponseEntity.ok(ApiResponse.success("Experience deleted successfully", null));
    }
}