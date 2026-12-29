package com.smartplacement.smartplacement.controller;

import com.smartplacement.smartplacement.dto.ApiResponse;
import com.smartplacement.smartplacement.dto.StudentSocialLinkRequest;
import com.smartplacement.smartplacement.dto.StudentSocialLinkResponse;
import com.smartplacement.smartplacement.service.StudentSocialLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/students/{studentId}/social-links")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class StudentSocialLinkController {

    private final StudentSocialLinkService linkService;

    // 1. Add or Update Social Link
    @PostMapping
    public ResponseEntity<ApiResponse<StudentSocialLinkResponse>> addOrUpdateLink(
            @PathVariable Long studentId,
            @Valid @RequestBody StudentSocialLinkRequest request) {
        StudentSocialLinkResponse response = linkService.addOrUpdateLink(studentId, request);
        return new ResponseEntity<>(
                ApiResponse.success("Social link saved successfully", response),
                HttpStatus.OK
        );
    }

    // 2. Get All Links for a Student
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentSocialLinkResponse>>> getLinks(
            @PathVariable Long studentId) {
        List<StudentSocialLinkResponse> links = linkService.getLinksByStudentId(studentId);
        return ResponseEntity.ok(ApiResponse.success("Social links retrieved successfully", links));
    }

    // 3. Delete Social Link
    @DeleteMapping("/{linkId}")
    public ResponseEntity<ApiResponse<Void>> deleteLink(
            @PathVariable Long studentId,
            @PathVariable Long linkId) {
        linkService.deleteLink(studentId, linkId);
        return ResponseEntity.ok(ApiResponse.success("Social link deleted successfully", null));
    }
}