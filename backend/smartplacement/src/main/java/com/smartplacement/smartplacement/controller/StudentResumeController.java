package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.StudentResumeResponse;
import com.smartplacement.smartplacement.service.StudentResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students/{studentId}/resumes")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentResumeController {

    private final StudentResumeService resumeService;

    // 1. Upload PDF Resume
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<StudentResumeResponse>> uploadResume(
            @PathVariable Long studentId,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "isDefault", defaultValue = "false") boolean isDefault,
            @RequestParam("file") MultipartFile file) {
        StudentResumeResponse response = resumeService.uploadResume(studentId, title, isDefault, file);
        return new ResponseEntity<>(
                ApiResponse.success("Resume uploaded successfully", response),
                HttpStatus.CREATED
        );
    }

    // 2. Get All Resumes for Student
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentResumeResponse>>> getResumes(@PathVariable Long studentId) {
        List<StudentResumeResponse> resumes = resumeService.getResumesByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success("Resumes retrieved successfully", resumes));
    }

    // 3. Set a Resume as Default
    @PatchMapping("/{resumeId}/default")
    public ResponseEntity<ApiResponse<StudentResumeResponse>> setDefaultResume(
            @PathVariable Long studentId,
            @PathVariable Long resumeId) {
        StudentResumeResponse response = resumeService.setDefaultResume(studentId, resumeId);
        return ResponseEntity.ok(ApiResponse.success("Default resume updated", response));
    }

    // 4. Download / View PDF file
    @GetMapping("/files/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String fileName) {
        Resource resource = resumeService.loadFileAsResource(fileName);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    // 5. Delete a Resume
    @DeleteMapping("/{resumeId}")
    public ResponseEntity<ApiResponse<Void>> deleteResume(
            @PathVariable Long studentId,
            @PathVariable Long resumeId) {
        resumeService.deleteResume(studentId, resumeId);
        return ResponseEntity.ok(ApiResponse.success("Resume deleted successfully", null));
    }
}