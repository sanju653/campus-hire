
package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.StudentCertificationRequest;
import com.smartplacement.smartplacement.dto.StudentCertificationResponse;
import com.smartplacement.smartplacement.service.StudentCertificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/students/{studentId}/certifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentCertificationController {

    private final StudentCertificationService certService;

    // 1. Add Certification
    @PostMapping
    public ResponseEntity<ApiResponse<StudentCertificationResponse>> addCertification(
            @PathVariable Long studentId,
            @Valid @RequestBody StudentCertificationRequest request) {
        StudentCertificationResponse response = certService.addCertification(studentId, request);
        return new ResponseEntity<>(
                ApiResponse.success("Certification added successfully", response),
                HttpStatus.CREATED
        );
    }

    // 2. Get All Certifications for a Student
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentCertificationResponse>>> getCertifications(
            @PathVariable Long studentId) {
        List<StudentCertificationResponse> certs = certService.getCertificationsByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success("Certifications retrieved successfully", certs));
    }

    // 3. Update Certification
    @PutMapping("/{certId}")
    public ResponseEntity<ApiResponse<StudentCertificationResponse>> updateCertification(
            @PathVariable Long studentId,
            @PathVariable Long certId,
            @Valid @RequestBody StudentCertificationRequest request) {
        StudentCertificationResponse response = certService.updateCertification(studentId, certId, request);
        return ResponseEntity.ok(ApiResponse.success("Certification updated successfully", response));
    }

    // 4. Delete Certification
    @DeleteMapping("/{certId}")
    public ResponseEntity<ApiResponse<Void>> deleteCertification(
            @PathVariable Long studentId,
            @PathVariable Long certId) {
        certService.deleteCertification(studentId, certId);
        return ResponseEntity.ok(ApiResponse.success("Certification deleted successfully", null));
    }
}