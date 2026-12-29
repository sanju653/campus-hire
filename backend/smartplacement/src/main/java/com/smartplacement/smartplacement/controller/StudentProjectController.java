package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.StudentProjectRequest;
import com.smartplacement.smartplacement.dto.StudentProjectResponse;
import com.smartplacement.smartplacement.service.StudentProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students/{studentId}/projects")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentProjectController {

    private final StudentProjectService projectService;

    // 1. Add Project
    @PostMapping
    public ResponseEntity<ApiResponse<StudentProjectResponse>> addProject(
            @PathVariable Long studentId,
            @Valid @RequestBody StudentProjectRequest request) {
        StudentProjectResponse response = projectService.addProject(studentId, request);
        return new ResponseEntity<>(
                ApiResponse.success("Project added successfully", response),
                HttpStatus.CREATED
        );
    }

    // 2. Get All Projects for a Student
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentProjectResponse>>> getProjects(@PathVariable Long studentId) {
        List<StudentProjectResponse> projects = projectService.getProjectsByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success("Projects retrieved successfully", projects));
    }

    // 3. Update Project
    @PutMapping("/{projectId}")
    public ResponseEntity<ApiResponse<StudentProjectResponse>> updateProject(
            @PathVariable Long studentId,
            @PathVariable Long projectId,
            @Valid @RequestBody StudentProjectRequest request) {
        StudentProjectResponse response = projectService.updateProject(studentId, projectId, request);
        return ResponseEntity.ok(ApiResponse.success("Project updated successfully", response));
    }

    // 4. Delete Project
    @DeleteMapping("/{projectId}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(
            @PathVariable Long studentId,
            @PathVariable Long projectId) {
        projectService.deleteProject(studentId, projectId);
        return ResponseEntity.ok(ApiResponse.success("Project deleted successfully", null));
    }
}