package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.StudentSkillRequest;
import com.smartplacement.smartplacement.dto.StudentSkillResponse;
import com.smartplacement.smartplacement.service.StudentSkillService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students/{studentId}/skills")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentSkillController {

    private final StudentSkillService skillService;

    // 1. Add Skill to Student Profile
    @PostMapping
    public ResponseEntity<ApiResponse<StudentSkillResponse>> addSkill(
            @PathVariable Long studentId,
            @Valid @RequestBody StudentSkillRequest request) {
        StudentSkillResponse response = skillService.addSkill(studentId, request);
        return new ResponseEntity<>(
                ApiResponse.success("Skill added successfully", response),
                HttpStatus.CREATED
        );
    }

    // 2. Get All Skills for a Student
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentSkillResponse>>> getSkills(@PathVariable Long studentId) {
        List<StudentSkillResponse> skills = skillService.getSkillsByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success("Skills retrieved successfully", skills));
    }

    // 3. Delete a Skill
    @DeleteMapping("/{skillId}")
    public ResponseEntity<ApiResponse<Void>> deleteSkill(
            @PathVariable Long studentId,
            @PathVariable Long skillId) {
        skillService.deleteSkill(studentId, skillId);
        return ResponseEntity.ok(ApiResponse.success("Skill deleted successfully", null));
    }
}